package me.qiooip.lazarus.modules.autosmelt.bukkit;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltApi;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltDrops;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltExperience;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltItems;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltRandom;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltSotw;
import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltStatistics;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

public final class AutoSmeltService implements AutoSmeltApi, Listener {

    private final AutoSmeltRandom random;
    private final AutoSmeltItems items;
    private final AutoSmeltDrops drops;
    private final AutoSmeltStatistics statistics;
    private final AutoSmeltExperience experience;
    private final AutoSmeltSotw sotw;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public AutoSmeltService(
        AutoSmeltRandom random,
        AutoSmeltItems items,
        AutoSmeltDrops drops,
        AutoSmeltStatistics statistics,
        AutoSmeltExperience experience,
        AutoSmeltSotw sotw,
        ListenerRegistrar listenerRegistrar
    ) {
        this.random = Objects.requireNonNull(random, "random");
        this.items = Objects.requireNonNull(items, "items");
        this.drops = Objects.requireNonNull(drops, "drops");
        this.statistics = Objects.requireNonNull(statistics, "statistics");
        this.experience = Objects.requireNonNull(experience, "experience");
        this.sotw = Objects.requireNonNull(sotw, "sotw");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getPlayer().getGameMode() == GameMode.CREATIVE) return;
        this.handleAutoSmelt(event.getPlayer(), event.getBlock(), event);
    }

    @Override
    public boolean handleAutoSmelt(Player player, Block block, Cancellable event) {
        if(!player.hasPermission("lazarus.autosmelt")) return false;

        ItemStack tool = player.getItemInHand();
        if(tool == null || tool.containsEnchantment(Enchantment.SILK_TOUCH)) return false;

        int xpToDrop = this.random.nextInt(3, 6);

        if(block.getType() == Material.IRON_ORE) {
            block.setType(Material.AIR);

            ItemStack iron = this.items.createItem(Material.IRON_INGOT);
            this.handleItemDrops(player, block, iron, xpToDrop);

            this.statistics.increaseMineBlock(player, Material.IRON_ORE);
            event.setCancelled(true);
            return true;
        } else if(block.getType() == Material.GOLD_ORE) {
            block.setType(Material.AIR);

            ItemStack gold = this.items.createItem(Material.GOLD_INGOT);
            this.handleItemDrops(player, block, gold, xpToDrop);

            this.statistics.increaseMineBlock(player, Material.GOLD_ORE);
            event.setCancelled(true);
            return true;
        }

        return false;
    }

    private void handleItemDrops(Player player, Block block, ItemStack drop, int expToDrop) {
        if(this.sotw.isActive()) {
            this.drops.addToInventoryOrDrop(player, drop);
        } else {
            this.drops.dropNaturally(block, drop);
        }

        this.experience.giveExp(player, expToDrop);
    }
}
