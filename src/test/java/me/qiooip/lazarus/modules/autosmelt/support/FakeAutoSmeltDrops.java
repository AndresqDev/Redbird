package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltDrops;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeAutoSmeltDrops implements AutoSmeltDrops {

    public final List<Block> naturalBlocks = new ArrayList<>();
    public final List<ItemStack> naturalItems = new ArrayList<>();
    public final List<Player> inventoryPlayers = new ArrayList<>();
    public final List<ItemStack> inventoryItems = new ArrayList<>();

    @Override
    public void dropNaturally(Block block, ItemStack item) {
        this.naturalBlocks.add(block);
        this.naturalItems.add(item);
    }

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        this.inventoryPlayers.add(player);
        this.inventoryItems.add(item);
    }
}
