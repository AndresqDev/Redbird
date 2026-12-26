package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwItems;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class FakeSotwItems implements SotwItems {

    public final List<ItemStack> drops = new ArrayList<>();
    public boolean silkTouch;
    public boolean ore;
    public final List<String> calls = new ArrayList<>();
    public int hasEnchantmentCalls;
    public Player damagedPlayer;
    public ItemStack blockDropsItem;
    public Block blockDropsBlock;
    public Enchantment lastEnchantment;
    public Material lastOreMaterial;
    public Player statisticPlayer;
    public Material statisticMaterial;

    @Override
    public void damageItemInHand(Player player) {
        this.calls.add("damage");
        this.damagedPlayer = player;
    }

    @Override
    public List<ItemStack> blockDrops(ItemStack item, Block block) {
        this.calls.add("drops");
        this.blockDropsItem = item;
        this.blockDropsBlock = block;
        return this.drops;
    }

    @Override
    public boolean hasEnchantment(ItemStack item, Enchantment enchantment) {
        this.calls.add("hasEnchantment");
        this.hasEnchantmentCalls++;
        this.lastEnchantment = enchantment;
        return this.silkTouch;
    }

    @Override
    public boolean isOre(Material material) {
        this.calls.add("isOre");
        this.lastOreMaterial = material;
        return this.ore;
    }

    @Override
    public void increaseMineBlockStatistic(Player player, Material material) {
        this.calls.add("statistic");
        this.statisticPlayer = player;
        this.statisticMaterial = material;
    }
}
