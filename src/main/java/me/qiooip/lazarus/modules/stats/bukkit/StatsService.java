package me.qiooip.lazarus.modules.stats.bukkit;

import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.stats.api.StatsInventories;
import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import me.qiooip.lazarus.modules.stats.api.StatsItems;
import me.qiooip.lazarus.modules.stats.api.StatsSettings;
import me.qiooip.lazarus.modules.stats.api.StatsStatistics;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class StatsService implements StatsApi, Listener {

    private final StatsSettings settings;
    private final StatsItems items;
    private final StatsInventories inventories;
    private final StatsStatistics statistics;
    private final ProfilesApi userdata;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, Inventory> stats = new HashMap<>();
    private final List<StatsEntry> statsItems = new ArrayList<>();
    private final Set<UUID> viewingStats = new HashSet<>();
    private boolean listenerRegistered;

    public StatsService(
        StatsSettings settings,
        StatsItems items,
        StatsInventories inventories,
        StatsStatistics statistics,
        ProfilesApi userdata,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.items = Objects.requireNonNull(items, "items");
        this.inventories = Objects.requireNonNull(inventories, "inventories");
        this.statistics = Objects.requireNonNull(statistics, "statistics");
        this.userdata = Objects.requireNonNull(userdata, "userdata");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        for(StatsItemTemplate template : this.settings.itemTemplates()) {
            ItemStack itemStack = this.items.parseItem(template.getMaterialId());
            if(itemStack == null) continue;

            this.statsItems.add(new StatsEntry(itemStack, template.getName(), template.getReplace(),
                template.getSlot()));
        }

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        try {
            this.stats.clear();
            this.statsItems.clear();
            this.viewingStats.clear();
        } finally {
            if(this.listenerRegistered) {
                this.listenerRegistrar.unregister(this);
                this.listenerRegistered = false;
            }
        }
    }

    @Override
    public void openStatsInventory(Player sender, Player player) {
        this.cacheInventory(player);

        Inventory inventory = this.stats.get(player.getUniqueId());
        this.updateItems(player, inventory);

        this.viewingStats.add(sender.getUniqueId());
        sender.openInventory(inventory);
    }

    private void cacheInventory(Player player) {
        if(this.stats.containsKey(player.getUniqueId())) return;

        String name = this.settings.inventoryName().replace("<player>", player.getName());
        Inventory inventory = this.inventories.createInventory(this.settings.inventorySize(), name);

        this.updateItems(player, inventory);
        this.stats.put(player.getUniqueId(), inventory);
    }

    private void updateItems(Player player, Inventory inventory) {
        Userdata data = this.userdata.getUserdata(player);

        for(StatsEntry entry : this.statsItems) {
            String name = this.replacedName(player, data, entry);

            if(name == null) {
                inventory.setItem(entry.slot, entry.item);
            } else {
                inventory.setItem(entry.slot, this.items.createNamedItem(entry.item, name));
            }
        }
    }

    private String replacedName(Player player, Userdata data, StatsEntry entry) {
        switch(entry.replace) {
            case "<kills>": return entry.name + data.getKills();
            case "<deaths>": return entry.name + data.getDeaths();
            case "<balance>": return entry.name + data.getBalance();
            case "<diamonds>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
            case "<emeralds>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.EMERALD_ORE);
            case "<gold>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.GOLD_ORE);
            case "<iron>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.IRON_ORE);
            case "<lapis>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.LAPIS_ORE);
            case "<coal>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.COAL_ORE);
            case "<redstone>": return entry.name + player.getStatistic(Statistic.MINE_BLOCK, Material.REDSTONE_ORE);
            default: return null;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(!this.viewingStats.contains(event.getWhoClicked().getUniqueId())) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        this.viewingStats.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        if(!this.items.isOre(event.getBlock().getType())) return;
        if(!event.getPlayer().getItemInHand().containsEnchantment(Enchantment.SILK_TOUCH)) return;

        this.statistics.decreaseMined(event.getPlayer(), event.getBlock().getType());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.stats.remove(event.getPlayer().getUniqueId());
    }

    private static final class StatsEntry {

        private final ItemStack item;
        private final String name;
        private final String replace;
        private final int slot;

        private StatsEntry(ItemStack item, String name, String replace, int slot) {
            this.item = item;
            this.name = name;
            this.replace = replace;
            this.slot = slot;
        }
    }
}
