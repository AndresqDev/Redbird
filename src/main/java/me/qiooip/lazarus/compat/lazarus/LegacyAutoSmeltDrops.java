package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltDrops;
import me.qiooip.lazarus.utils.PlayerUtils;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class LegacyAutoSmeltDrops implements AutoSmeltDrops {

    @Override
    public void dropNaturally(Block block, ItemStack item) {
        block.getWorld().dropItemNaturally(block.getLocation(), item);
    }

    @Override
    public void addToInventoryOrDrop(Player player, ItemStack item) {
        PlayerUtils.addToInventoryOrDropToFloor(player, item);
    }
}
