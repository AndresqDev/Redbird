package me.qiooip.lazarus.modules.loot.bukkit;

import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;
import me.qiooip.lazarus.modules.loot.api.LootSettings;
import me.qiooip.lazarus.modules.loot.storage.LootRepository;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

public final class LootService implements Listener {

    private final LootRepository repository;
    private final LootSettings settings;
    private final LootMessages messages;
    private final ListenerRegistrar listenerRegistrar;

    private List<LootData> loots;
    private final List<UUID> editingLoot;
    private boolean listenerRegistered;

    public LootService(
        LootRepository repository,
        LootSettings settings,
        LootMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");

        this.loots = new ArrayList<>();
        this.editingLoot = new ArrayList<>();
    }

    public void start() {
        this.loots = this.repository.load();
        this.setupDefaultLoot();

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.saveLoot();
        this.clearState();
    }

    public void clearState() {
        if(this.loots != null) {
            this.loots.clear();
        }
        this.editingLoot.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void saveLoot() {
        if(this.loots == null) return;

        this.repository.save(this.loots);
    }

    private void setupDefaultLoot() {
        if(this.getLootByName("Conquest") == null) this.createLoot("Conquest");
        if(this.getLootByName("EnderDragon") == null) this.createLoot("EnderDragon");
        if(this.getLootByName("DTC") == null) this.createLoot("DTC");
    }

    public LootData createLoot(String name) {
        ItemStack cookie = new ItemStack(Material.COOKIE, 1, (short) 0);
        ItemMeta meta = cookie.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', "&cDefault loot (Please change)"));
        cookie.setItemMeta(meta);

        int inventorySize = this.settings.inventorySize();
        Inventory inventory = Bukkit.createInventory(null, inventorySize,
            this.settings.inventoryName().replace("<event>", name));
        inventory.setItem(inventorySize / 2, cookie);

        LootData loot = new LootData();
        loot.setName(name);
        loot.setAmount(-1);
        loot.setItems(getRealItems(inventory.getContents()));
        loot.setInventory(inventory);

        this.loots.add(loot);
        return loot;
    }

    public void removeLoot(String name) {
        this.loots.remove(this.getLootByName(name));
        this.saveLoot();
    }

    public LootData getLootByName(String name) {
        return this.loots.stream().filter(loot -> loot.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    private LootData getLootByInventoryName(String name) {
        return this.loots.stream().filter(loot -> loot.getInventory().getName().equals(name)).findFirst().orElse(null);
    }

    public void editLoot(Player player, LootData loot) {
        this.editingLoot.add(player.getUniqueId());
        player.openInventory(loot.getInventory());
    }

    public void clearLoot(LootData loot) {
        loot.getInventory().clear();
        loot.setItems(getRealItems(loot.getInventory().getContents()));
    }

    public void listLoots(CommandSender sender) {
        sender.sendMessage(this.messages.message(LootMessage.COMMAND_HEADER));
        sender.sendMessage(this.messages.message(LootMessage.LIST_TITLE));

        this.loots.stream().sorted(Comparator.comparing(LootData::getName)).forEach(loot ->
            sender.sendMessage(this.messages.message(LootMessage.LIST_FORMAT).replace("<loot>", loot.getName())
                .replace("<itemcount>", String.valueOf(loot.getItems().length))
                .replace("<amount>", loot.getAmount() == -1 ? String.valueOf(this.settings.defaultRewardAmount())
                    : String.valueOf(loot.getAmount())))
        );

        sender.sendMessage(this.messages.message(LootMessage.COMMAND_FOOTER));
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        if(this.editingLoot.contains(player.getUniqueId())) return;

        LootData loot = this.getLootByInventoryName(event.getInventory().getName());
        if(loot == null) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if(!(event.getPlayer() instanceof Player)) return;

        Player player = (Player) event.getPlayer();
        if(!this.editingLoot.contains(player.getUniqueId())) return;

        LootData loot = this.getLootByInventoryName(event.getInventory().getName());
        if(loot == null) return;

        this.editingLoot.remove(player.getUniqueId());
        loot.setItems(getRealItems(loot.getInventory().getContents()));

        player.sendMessage(this.messages.prefix() + this.messages.message(LootMessage.EDIT_EDITED)
            .replace("<loot>", loot.getName()));
    }

    private static ItemStack[] getRealItems(ItemStack[] items) {
        return Stream.of(items).filter(item -> item != null && item.getType() != Material.AIR).toArray(ItemStack[]::new);
    }
}
