package me.qiooip.lazarus.modules.kits.bukkit;

import me.qiooip.lazarus.modules.factions.api.TerritoryQuery;
import me.qiooip.lazarus.modules.kits.api.KitMessage;
import me.qiooip.lazarus.modules.kits.api.KitMessages;
import me.qiooip.lazarus.modules.kits.api.KitSettings;
import me.qiooip.lazarus.modules.kits.bukkit.command.KitCommandTarget;
import me.qiooip.lazarus.modules.kits.domain.KitAccessPolicy;
import me.qiooip.lazarus.modules.kits.domain.KitCooldownPolicy;
import me.qiooip.lazarus.modules.kits.domain.KitType;
import me.qiooip.lazarus.modules.kits.storage.KitItemCodec;
import me.qiooip.lazarus.modules.kits.storage.KitRecord;
import me.qiooip.lazarus.modules.kits.storage.KitRepository;
import me.qiooip.lazarus.modules.profiles.api.PlayerKitDelays;
import me.qiooip.lazarus.modules.staff.api.StaffModeQuery;
import org.apache.commons.lang.time.DurationFormatUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Sign;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class KitsService implements KitCommandTarget {

    private final Plugin plugin;
    private final KitRepository repository;
    private final KitDataMapper mapper;
    private final KitMessages messages;
    private final KitSettings settings;
    private final PlayerKitDelays kitDelays;
    private final TerritoryQuery territoryQuery;
    private final StaffModeQuery staffModeQuery;
    private final KitAccessPolicy accessPolicy = new KitAccessPolicy(false);
    private final KitCooldownPolicy cooldownPolicy = new KitCooldownPolicy();

    private final List<KitData> kits = new ArrayList<>();
    private final Map<String, List<String>> kitFormatOverrides = new HashMap<>();
    private final Map<UUID, String> editingKits = new HashMap<>();
    private final Map<Location, KitData> kitSignCache = new HashMap<>();

    public KitsService(
        Plugin plugin,
        KitRepository repository,
        KitItemCodec codec,
        KitMessages messages,
        KitSettings settings,
        PlayerKitDelays kitDelays,
        TerritoryQuery territoryQuery,
        StaffModeQuery staffModeQuery
    ) {
        this.plugin = plugin;
        this.repository = repository;
        this.mapper = new KitDataMapper(codec);
        this.messages = messages;
        this.settings = settings;
        this.kitDelays = kitDelays;
        this.territoryQuery = territoryQuery;
        this.staffModeQuery = staffModeQuery;
    }

    public void loadKitFormats() {
        Map<String, List<String>> overrides = this.settings.kitSignFormatOverrides();
        this.kitFormatOverrides.clear();
        overrides.forEach((kitName, lines) -> this.kitFormatOverrides.put(kitName.toUpperCase(),
            lines.stream().map(this::translate).collect(Collectors.toList())));
    }

    public void loadKits() {
        this.kits.clear();
        for (KitRecord record : this.repository.load()) {
            KitData kit = this.mapper.fromRecord(record);
            if (kit == null) continue;
            this.kits.add(kit);
        }
    }

    public void saveKits() {
        List<KitRecord> records = new ArrayList<>();
        for (KitData kit : this.kits) {
            records.add(this.mapper.toRecord(kit));
        }
        this.repository.saveAll(records);
    }

    public void clear() {
        this.kits.clear();
        this.kitFormatOverrides.clear();
        this.editingKits.clear();
        this.kitSignCache.clear();
    }

    public void createKit(String name, KitType kitType, int delay) {
        KitData kit = new KitData();
        kit.setName(name);
        kit.setType(kitType);
        kit.setDelay(delay);
        kit.setPermission("lazarus.kit." + name);
        kit.setContents(new ItemStack[36]);
        kit.setArmor(new ItemStack[4]);
        this.kits.add(kit);
    }

    public void removeKit(KitData kit) {
        this.kits.remove(kit);
        this.repository.remove(kit.getName());
    }

    public KitData getKit(String name) {
        return this.kits.stream().filter(kit -> kit.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public void applyKitWithoutChecks(Player player, String kitName) {
        this.getKit(kitName).applyKit(player);
    }

    private boolean hasKitPermission(Player player, KitData kit) {
        if (player.isOp()) {
            return this.accessPolicy.canUse(kit.getType(), true, false, false);
        }
        if (kit.getType() == KitType.SPECIAL) {
            return this.accessPolicy.canUse(kit.getType(), false, false, false);
        }
        if (kit.getType() == KitType.KITMAP) {
            return new KitAccessPolicy(this.settings.kitmapModeEnabled()).canUse(kit.getType(), false, false, false);
        }

        boolean kitPermission = player.hasPermission(kit.getPermission());
        boolean wildcardPermission = !kitPermission && player.hasPermission("lazarus.kit.*");
        return this.accessPolicy.canUse(kit.getType(), false, kitPermission, wildcardPermission);
    }

    private boolean isEditingKit(Player player) {
        return this.editingKits.containsKey(player.getUniqueId());
    }

    private String getCooldownString(Player player, KitData kit) {
        Long availableAt = this.kitDelays.get(player.getUniqueId(), kit.getName());
        return DurationFormatUtils.formatDurationWords(availableAt - System.currentTimeMillis(), true, true);
    }

    private void applyKitCooldown(Player player, KitData kit) {
        long availableAt = kit.getDelay() == -1
            ? this.cooldownPolicy.nextAvailableAt(-1, 0L)
            : this.cooldownPolicy.nextAvailableAt(kit.getDelay(), System.currentTimeMillis());
        this.kitDelays.put(player.getUniqueId(), kit.getName(), availableAt);
    }

    public void editKit(Player player, KitData kit) {
        this.editingKits.put(player.getUniqueId(), kit.getName());

        Inventory inventory = Bukkit.createInventory(null, 54, this.translate("&3Kit: &c" + kit.getName()));
        inventory.setContents(kit.getContents());
        IntStream.rangeClosed(45, 48).forEach(i -> inventory.setItem(i, kit.getArmor()[i - 45]));

        ItemStack placeholder = this.namedItem(Material.STAINED_GLASS_PANE, 1, 7, ChatColor.RED + "Kit Editor");
        IntStream.rangeClosed(36, 44).forEach(i -> inventory.setItem(i, placeholder));
        IntStream.rangeClosed(49, 51).forEach(i -> inventory.setItem(i, placeholder));

        inventory.setItem(52, this.namedItem(Material.STAINED_CLAY, 1, 14, ChatColor.RED + "Close Editor"));
        inventory.setItem(53, this.namedItem(Material.STAINED_CLAY, 1, 5, ChatColor.GREEN + "Save Kit"));

        player.openInventory(inventory);
    }

    private boolean isOnCooldown(Player player, KitData kit) {
        if (kit.getDelay() == 0) return false;
        if (player.hasPermission("lazarus.kits.delay.bypass")) return false;
        if (!this.kitDelays.contains(player.getUniqueId(), kit.getName())) return false;

        Long availableAt = this.kitDelays.get(player.getUniqueId(), kit.getName());
        long now = availableAt == -1L ? 0L : System.currentTimeMillis();
        return this.cooldownPolicy.isOnCooldown(kit.getDelay(), false, availableAt, now);
    }

    public void listKits(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.COMMANDS_FOR_PLAYERS_ONLY));
            return;
        }

        Player player = (Player) sender;
        StringJoiner availableKits = new StringJoiner(this.translate("&7, "));

        this.kits.stream().sorted(Comparator.comparing(KitData::getName)).forEach(kit -> {
            if (!this.hasKitPermission(player, kit)) return;

            if (this.isOnCooldown(player, kit)) {
                availableKits.add(this.translate("&c" + kit.getName()));
                return;
            }

            availableKits.add(this.translate("&a" + kit.getName()));
        });

        if (availableKits.length() == 0) {
            sender.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.LIST_NO_KITS));
            return;
        }

        sender.sendMessage(this.messages.message(KitMessage.LIST_FORMAT).replace("<kits>", availableKits.toString()));
    }

    public void giveKit(Player player, KitData kit) {
        if (!this.hasKitPermission(player, kit)) {
            player.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.NO_PERMISSION).replace("<kit>", kit.getName()));
            return;
        }

        if (kit.getType() == KitType.KITMAP && !this.territoryQuery.isSafeZone(player)) {
            player.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.KITMAP_ONLY_IN_SAFEZONE));
            return;
        }

        if (this.isOnCooldown(player, kit)) {
            if (kit.getDelay() == -1) {
                player.sendMessage(this.messages.kitPrefix()
                    + this.messages.message(KitMessage.ONE_TIME_ONLY).replace("<kit>", kit.getName()));
            } else {
                player.sendMessage(this.messages.kitPrefix() + this.messages.message(KitMessage.COOLDOWN)
                    .replace("<kit>", kit.getName()).replace("<time>", this.getCooldownString(player, kit)));
            }
            return;
        }

        this.applyKitCooldown(player, kit);
        kit.applyKit(player);

        if (kit.getType() != KitType.KITMAP && player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.FULL_INVENTORY));
        }

        player.updateInventory();
        player.sendMessage(this.messages.kitPrefix()
            + this.messages.message(KitMessage.EQUIPPED).replace("<kit>", kit.getName()));
    }

    public void giveKitWithCommand(CommandSender sender, Player player, KitData kit) {
        kit.applyKit(player);

        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.FULL_INVENTORY));
        }

        player.updateInventory();
        player.sendMessage(this.messages.kitPrefix()
            + this.messages.message(KitMessage.EQUIPPED).replace("<kit>", kit.getName()));

        sender.sendMessage(this.messages.kitPrefix()
            + this.messages.message(KitMessage.APPLIED_OTHERS)
                .replace("<kit>", kit.getName())
                .replace("<player>", player.getName()));
    }

    private KitData getKitFromSign(Sign sign) {
        KitData kitData = null;
        int kitNameIndex = -1;

        for (int i = 0; i < 4; i++) {
            String kitNameLine = sign.getLine(i);
            String kitName = ChatColor.stripColor(kitNameLine);

            kitData = this.getKit(kitName);

            if (kitData != null) {
                kitNameIndex = i;
                break;
            }
        }

        if (kitData == null) return null;

        List<String> kitFormat = this.kitFormatOverrides
            .getOrDefault(kitData.getName().toUpperCase(), this.settings.kitSignFormat());

        for (int i = 0; i < 4; i++) {
            if (i == kitNameIndex) continue;
            if (!sign.getLine(i).equals(kitFormat.get(i))) return null;
        }

        return kitData;
    }

    public void handleInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        if (!this.isEditingKit(player) || event.getSlotType() == InventoryType.SlotType.OUTSIDE) return;

        KitData kit = this.getKit(this.editingKits.get(player.getUniqueId()));
        if (kit == null) return;

        if (kit.shouldCancelEvent(event.getSlot())) {
            event.setCancelled(true);
        }

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) return;

        if (item.getItemMeta().getDisplayName().contains("Close Editor")) {
            Bukkit.getScheduler().runTask(this.plugin, () -> player.closeInventory());
            return;
        }

        if (item.getItemMeta().getDisplayName().contains("Save Kit")) {
            if (kit.getType() == KitType.KITMAP || kit.getType() == KitType.SPECIAL) {
                IntStream.range(0, 36).forEach(i -> kit.getContents()[i] = event.getInventory().getItem(i));
            } else {
                ItemStack[] contents = new ItemStack[36];
                System.arraycopy(event.getInventory().getContents(), 0, contents, 0, contents.length);
                kit.setContents(getRealItems(contents));
            }

            ItemStack[] armor = kit.getArmor();
            IntStream.rangeClosed(45, 48).forEach(i -> armor[i - 45] = event.getInventory().getItem(i));

            this.editingKits.remove(player.getUniqueId());
            player.sendMessage(this.messages.kitPrefix()
                + this.messages.message(KitMessage.EDIT_EDITED).replace("<kit>", kit.getName()));

            Bukkit.getScheduler().runTask(this.plugin, () -> player.closeInventory());
        }
    }

    public void handlePlayerJoin(PlayerJoinEvent event) {
        if (!this.settings.firstJoinKitEnabled() || event.getPlayer().hasPlayedBefore()) return;

        KitData kit = this.getKit(this.settings.firstJoinKit());
        if (kit == null) return;

        Bukkit.getScheduler().runTaskLater(this.plugin, () -> this.giveKit(event.getPlayer(), kit), 5L);
    }

    public void handleSignChange(SignChangeEvent event) {
        if (!event.getPlayer().hasPermission("lazarus.kits.sign.create")) return;

        int kitNameLine = -1;

        for (int i = 0; i < 3; i++) {
            if (containsIgnoreCase(event.getLine(i), "kit")) {
                kitNameLine = i + 1;
                break;
            }
        }

        if (kitNameLine == -1) {
            return;
        }

        KitData kit = this.getKit(event.getLine(kitNameLine));
        if (kit == null) return;

        List<String> kitFormat = this.kitFormatOverrides
            .getOrDefault(kit.getName().toUpperCase(), this.settings.kitSignFormat());

        for (int i = 0; i < 4; i++) {
            event.setLine(i, kitFormat.get(i).replace("<kitName>", kit.getName()));
        }
    }

    public void handlePlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (event.getClickedBlock().getType() != Material.SIGN_POST && event.getClickedBlock().getType() != Material.WALL_SIGN) return;

        KitData kitData = this.kitSignCache.get(event.getClickedBlock().getLocation());

        if (kitData == null) {
            Sign sign = (Sign) event.getClickedBlock().getState();

            kitData = this.getKitFromSign(sign);
            if (kitData == null) return;

            this.kitSignCache.put(sign.getLocation(), kitData);
        }

        if (this.staffModeQuery.isInStaffMode(event.getPlayer())) {
            event.getPlayer().sendMessage(this.messages.prefix()
                + this.messages.message(KitMessage.STAFF_MODE_INTERACT_DENY));
            return;
        }

        event.setCancelled(true);
        this.giveKit(event.getPlayer(), kitData);
    }

    public void handleBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.SIGN_POST && event.getBlock().getType() != Material.WALL_SIGN) return;

        this.kitSignCache.remove(event.getBlock().getLocation());
    }

    private ItemStack namedItem(Material material, int amount, int durability, String name) {
        ItemStack itemStack = new ItemStack(material, amount, (short) durability);
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.setDisplayName(this.translate(name));
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private static ItemStack[] getRealItems(ItemStack[] items) {
        return Stream.of(items).filter(item -> item != null && item.getType() != Material.AIR).toArray(ItemStack[]::new);
    }

    private static boolean containsIgnoreCase(String line, String value) {
        return line.toLowerCase().contains(value.toLowerCase());
    }

    private String translate(String line) {
        return ChatColor.translateAlternateColorCodes('&', line);
    }
}
