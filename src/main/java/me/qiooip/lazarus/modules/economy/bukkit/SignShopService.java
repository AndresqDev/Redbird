package me.qiooip.lazarus.modules.economy.bukkit;

import me.qiooip.lazarus.modules.economy.api.Cancellable;
import me.qiooip.lazarus.modules.economy.api.EconomyApi;
import me.qiooip.lazarus.modules.economy.api.SignShopMessage;
import me.qiooip.lazarus.modules.economy.api.SignShopMessages;
import me.qiooip.lazarus.modules.economy.api.SignShopScheduler;
import me.qiooip.lazarus.modules.economy.api.SignShopSettings;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class SignShopService {

    private final EconomyApi economy;
    private final SignShopSettings settings;
    private final SignShopMessages messages;
    private final SignShopItems items;
    private final SignShopScheduler scheduler;
    private final Map<Location, ShopSign> signCache;
    private final Map<UUID, Map<Sign, Cancellable>> signUpdate;

    private int buyMaterialLine;
    private int buyAmountLine;
    private int buyPriceLine;
    private int sellMaterialLine;
    private int sellAmountLine;
    private int sellPriceLine;

    public SignShopService(
        EconomyApi economy,
        SignShopSettings settings,
        SignShopMessages messages,
        SignShopItems items,
        SignShopScheduler scheduler
    ) {
        this.economy = Objects.requireNonNull(economy, "economy");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.items = Objects.requireNonNull(items, "items");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.signCache = new HashMap<>();
        this.signUpdate = new HashMap<>();
    }

    public void start() {
        this.buyMaterialLine = this.getSignLineWithPlaceholder(this.settings.buySignLines(), "<material>", 1);
        this.buyAmountLine = this.getSignLineWithPlaceholder(this.settings.buySignLines(), "<amount>", 2);
        this.buyPriceLine = this.getSignLineWithPlaceholder(this.settings.buySignLines(), "<price>", 3);
        this.sellMaterialLine = this.getSignLineWithPlaceholder(this.settings.sellSignLines(), "<material>", 1);
        this.sellAmountLine = this.getSignLineWithPlaceholder(this.settings.sellSignLines(), "<amount>", 2);
        this.sellPriceLine = this.getSignLineWithPlaceholder(this.settings.sellSignLines(), "<price>", 3);
    }

    public void stop() {
        this.signCache.clear();
        this.signUpdate.clear();
    }

    private ShopSign getShopSign(Player player, String[] lines, Location location, boolean create) {
        if(this.signCache.containsKey(location)) {
            return this.signCache.get(location);
        }

        SignShopType type;

        if(lines[0].equalsIgnoreCase(create ? "[buy]" : this.settings.buySignLines().get(0))) {
            type = SignShopType.BUY;
        } else if(lines[0].equalsIgnoreCase(create ? "[sell]" : this.settings.sellSignLines().get(0))) {
            type = SignShopType.SELL;
        } else {
            return null;
        }

        int materialLine = type == SignShopType.BUY ? this.buyMaterialLine : this.sellMaterialLine;

        ItemStack item;
        String materialName;

        if(lines[materialLine].equalsIgnoreCase("Crowbar")) {
            item = this.items.crowbar();
            materialName = "Crowbar";
        } else {
            item = this.items.parseItem(lines[materialLine]);

            if(item == null) {
                player.sendMessage(this.messages.prefix() + this.messages.message(SignShopMessage.INVALID_MATERIAL));
                return null;
            }

            materialName = this.items.itemName(item);
            materialName = materialName.length() > 15 ? item.getTypeId() + ":" + item.getDurability() : materialName;
        }

        int amountLine = type == SignShopType.BUY ? this.buyAmountLine : this.sellAmountLine;
        int amount;

        try {
            amount = Math.abs(Integer.parseInt(lines[amountLine].replaceAll("[^0-9]", "")));
        } catch(NumberFormatException e) {
            player.sendMessage(this.messages.prefix() + this.messages.message(SignShopMessage.INVALID_AMOUNT));
            return null;
        }

        int priceLine = type == SignShopType.BUY ? this.buyPriceLine : this.sellPriceLine;
        int price;

        try {
            price = Math.abs(Integer.parseInt(lines[priceLine].replaceAll("[^0-9]", "")));
        } catch(NumberFormatException e) {
            player.sendMessage(this.messages.prefix() + this.messages.message(SignShopMessage.INVALID_PRICE));
            return null;
        }

        ShopSign shopSign = new ShopSign(type, materialName, item, amount, price);
        this.signCache.put(location, shopSign);

        return shopSign;
    }

    private int getSignLineWithPlaceholder(List<String> lines, String placeholder, int def) {
        for(int i = 0; i < 4; i++) {
            if(lines.get(i).contains(placeholder)) return i;
        }

        return def;
    }

    private void sendShopSignChange(Player player, Sign sign, String message) {
        player.sendSignChange(sign.getLocation(), new String[] { message, sign.getLine(1), sign.getLine(2), sign.getLine(3) });
    }

    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getBlock().getType() != Material.WALL_SIGN && event.getBlock().getType() != Material.SIGN_POST) return;
        this.signCache.remove(event.getBlock().getLocation());
    }

    public void onSignChange(SignChangeEvent event) {
        Player player = event.getPlayer();
        if(!player.hasPermission("lazarus.economy.sign.create")) return;

        String[] lines = event.getLines();

        ShopSign shopSign = this.getShopSign(player, lines, event.getBlock().getLocation(), true);
        if(shopSign == null) return;

        for(int i = 0; i < 4; i++) {
            List<String> signLines = shopSign.getType() == SignShopType.BUY
                ? this.settings.buySignLines()
                : this.settings.sellSignLines();

            event.setLine(i, signLines.get(i)
                .replace("<material>", shopSign.getMaterialName())
                .replace("<amount>", String.valueOf(shopSign.getAmount()))
                .replace("<price>", String.valueOf(shopSign.getPrice())));
        }
    }

    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if(block.getType() != Material.SIGN_POST && block.getType() != Material.WALL_SIGN) return;

        Sign sign = (Sign) block.getState();
        if(!sign.getLine(0).equals(this.settings.buySignLines().get(0))
            && !sign.getLine(0).equals(this.settings.sellSignLines().get(0))) return;

        Player player = event.getPlayer();

        ShopSign shopSign = this.getShopSign(player, sign.getLines(), sign.getLocation(), false);
        if(shopSign == null) return;

        event.setUseInteractedBlock(Result.DENY);

        Map<Sign, Cancellable> updates = this.signUpdate.get(player.getUniqueId());
        Cancellable previous = updates == null ? null : updates.get(sign);
        if(previous != null) previous.cancel();
        Cancellable handle = this.scheduler.schedule(
            () -> player.sendSignChange(sign.getLocation(), sign.getLines()), 40L);
        if(updates == null) {
            updates = new HashMap<>();
            this.signUpdate.put(player.getUniqueId(), updates);
        }
        updates.put(sign, handle);

        if(shopSign.getType() == SignShopType.BUY) {
            if(player.getInventory().firstEmpty() == -1) {
                this.sendShopSignChange(player, sign, this.messages.message(SignShopMessage.NO_SPACE));
                return;
            }

            if(this.economy.getBalance(player) < shopSign.getPrice()) {
                this.sendShopSignChange(player, sign, this.messages.message(SignShopMessage.CANNOT_AFFORD));
                return;
            }

            this.economy.removeBalance(player, shopSign.getPrice());
            this.sendShopSignChange(player, sign, this.messages.message(SignShopMessage.BOUGHT));

            player.getInventory().addItem(this.items.withAmount(shopSign.getItem(), shopSign.getAmount()));
            player.updateInventory();
            return;
        }

        if(shopSign.getType() == SignShopType.SELL) {
            if(!player.getInventory().contains(shopSign.getItem().getType())) {
                this.sendShopSignChange(player, sign, this.messages.message(SignShopMessage.NOT_CARRYING));
                return;
            }

            int amount = Math.min(this.items.itemAmount(player, shopSign.getItem()), shopSign.getAmount());

            float price = amount > shopSign.getAmount() ? shopSign.getPrice()
                : ((amount / (float) shopSign.getAmount()) * shopSign.getPrice());

            this.economy.addBalance(player, (int) price);
            this.sendShopSignChange(player, sign, this.messages.message(SignShopMessage.SOLD));

            this.items.removeItem(player.getInventory(), shopSign.getItem(), amount);
            player.updateInventory();
        }
    }
}
