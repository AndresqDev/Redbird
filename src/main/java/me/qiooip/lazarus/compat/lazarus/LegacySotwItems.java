package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwItems;
import me.qiooip.lazarus.utils.item.ItemUtils;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacySotwItems implements SotwItems {

    @Override
    public void damageItemInHand(Player player) {
        NmsUtils.getInstance().damageItemInHand(player);
    }

    @Override
    public List<ItemStack> blockDrops(ItemStack item, Block block) {
        return NmsUtils.getInstance().getBlockDrops(item, block);
    }

    @Override
    public boolean hasEnchantment(ItemStack item, Enchantment enchantment) {
        return ItemUtils.hasEnchantment(item, enchantment);
    }

    @Override
    public boolean isOre(Material material) {
        return ItemUtils.isOre(material);
    }

    @Override
    public void increaseMineBlockStatistic(Player player, Material material) {
        NmsUtils.getInstance().increaseStatistic(player, Statistic.MINE_BLOCK, material);
    }
}
