package me.qiooip.lazarus.modules.restore.bukkit;

import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.api.RestoreBroadcasts;
import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import me.qiooip.lazarus.modules.restore.api.RestoreMessages;
import me.qiooip.lazarus.modules.restore.api.RestorePlayers;
import me.qiooip.lazarus.modules.restore.api.RestoreScheduler;
import me.qiooip.lazarus.modules.restore.api.RestoreSettings;
import me.qiooip.lazarus.modules.restore.storage.RestoreRepository;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.IntStream;

public final class RestoreService implements RestoreApi, Listener {

    private final RestoreRepository repository;
    private final RestoreSettings settings;
    private final RestoreMessages messages;
    private final RestoreBroadcasts broadcasts;
    private final RestorePlayers players;
    private final RestoreScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;

    private Map<UUID, InventoryData> inventories;
    private boolean listenerRegistered;
    private boolean started;

    public RestoreService(
        RestoreRepository repository,
        RestoreSettings settings,
        RestoreMessages messages,
        RestoreBroadcasts broadcasts,
        RestorePlayers players,
        RestoreScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.players = Objects.requireNonNull(players, "players");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.inventories = this.repository.load(this.settings.fileCacheHours());
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
    }

    public void stop() {
        try {
            if(this.started && this.inventories != null) {
                this.repository.save(this.inventories);
            }
        } finally {
            if(this.inventories != null) {
                this.inventories.clear();
            }

            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }

            this.started = false;
        }
    }

    @Override
    public void saveInventoryUponDeath(Player player) {
        if(!this.settings.enabled()) return;

        this.inventories.put(player.getUniqueId(), new InventoryData(player.getInventory()
            .getContents(), player.getInventory().getArmorContents()));
    }

    private void restorePlayerInventory(Player player, Player target) {
        InventoryData data = this.inventories.remove(target.getUniqueId());

        target.getInventory().setContents(data.getContents());
        target.getInventory().setArmorContents(data.getArmor());

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(RestoreMessage.INVENTORY_RESTORE_RESTORED_SENDER)
            .replace("<player>", player.getName())
            .replace("<target>", target.getName()));

        target.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.INVENTORY_RESTORE_RESTORED_PLAYER)
            .replace("<player>", player.getName()));

        this.repository.delete(target.getUniqueId());
    }

    @Override
    public void openRestoreInventory(Player player, Player target) {
        InventoryData data = this.inventories.get(target.getUniqueId());

        if(data == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.INVENTORY_RESTORE_NOTHING_TO_RESTORE)
                .replace("<target>", target.getName()));
            return;
        }

        Inventory inventory = Bukkit.createInventory(null, 54, target.getName() + "'s Inventory");

        inventory.setContents(data.getContents());
        IntStream.rangeClosed(45, 48).forEach(i -> inventory.setItem(i, data.getArmor()[i - 45]));

        ItemStack placeholder = namedItem(Material.STAINED_GLASS_PANE, 1, (byte) 7,
            ChatColor.RED + "Inventory Preview");
        IntStream.rangeClosed(36, 44).forEach(i -> inventory.setItem(i, placeholder));
        IntStream.rangeClosed(49, 51).forEach(i -> inventory.setItem(i, placeholder));

        inventory.setItem(52, namedItem(Material.STAINED_CLAY, 1, (byte) 14,
            ChatColor.RED + "Close Preview"));
        inventory.setItem(53, namedItem(Material.STAINED_CLAY, 1, (byte) 5,
            ChatColor.GREEN + "Rollback Inventory (" + target.getName() + ")"));

        player.openInventory(inventory);
    }

    private static ItemStack namedItem(Material material, int amount, byte data, String name) {
        ItemStack item = new ItemStack(material, amount, (short) data);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(!event.getInventory().getName().endsWith("'s Inventory")) return;
        if(event.getSlotType() == InventoryType.SlotType.OUTSIDE) return;

        event.setCancelled(true);

        ItemStack item = event.getCurrentItem();
        if(item == null || !item.hasItemMeta()) return;
        if(!item.getItemMeta().hasDisplayName()) return;

        Player player = (Player) event.getWhoClicked();

        if(item.getItemMeta().getDisplayName().contains("Close Preview")) {
            this.scheduler.runSync(player::closeInventory);
            return;
        }

        if(item.getItemMeta().getDisplayName().contains("Rollback Inventory")) {
            String playerName = event.getInventory().getName().split("'")[0];
            Player target = this.players.findOnline(playerName);

            if(target != null) {
                this.restorePlayerInventory(player, target);
            } else {
                player.sendMessage(this.messages.prefix() + this.messages.message(RestoreMessage.COMMANDS_PLAYER_NOT_ONLINE)
                    .replace("<player>", playerName));
            }

            this.scheduler.runSync(player::closeInventory);
        }
    }
}
