package me.qiooip.lazarus.modules.basecommands.support;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;

public final class TestBaseCommandsItem extends ItemStack {

    private final Material material;
    private final Map<Enchantment, Integer> enchantments = new HashMap<>();
    private int amount;
    private short durability;
    private TestBaseCommandsMeta meta;

    public TestBaseCommandsItem(Material material) {
        this(material, 1, 0);
    }

    public TestBaseCommandsItem(Material material, int amount, int durability) {
        super(material);
        this.material = material;
        this.amount = amount;
        this.durability = (short) durability;
        this.meta = new TestBaseCommandsMeta(material);
    }

    @Override
    public Material getType() {
        return this.material;
    }

    @Override
    public int getTypeId() {
        return this.material.getId();
    }

    @Override
    public int getAmount() {
        return this.amount;
    }

    @Override
    public void setAmount(int amount) {
        this.amount = amount;
    }

    @Override
    public short getDurability() {
        return this.durability;
    }

    @Override
    public void setDurability(short durability) {
        this.durability = durability;
    }

    @Override
    public void addUnsafeEnchantment(Enchantment enchantment, int level) {
        this.enchantments.put(enchantment, level);
    }

    @Override
    public void addEnchantment(Enchantment enchantment, int level) {
        this.enchantments.put(enchantment, level);
    }

    @Override
    public int removeEnchantment(Enchantment enchantment) {
        Integer removed = this.enchantments.remove(enchantment);
        return removed == null ? 0 : removed;
    }

    @Override
    public int getEnchantmentLevel(Enchantment enchantment) {
        return this.enchantments.getOrDefault(enchantment, 0);
    }

    @Override
    public Map<Enchantment, Integer> getEnchantments() {
        return new HashMap<>(this.enchantments);
    }

    @Override
    public boolean containsEnchantment(Enchantment enchantment) {
        return this.enchantments.containsKey(enchantment);
    }

    @Override
    public ItemMeta getItemMeta() {
        return this.meta.asMeta();
    }

    @Override
    public boolean setItemMeta(ItemMeta meta) {
        this.meta = new TestBaseCommandsMeta(this.material);
        this.meta.copyFrom(meta);
        return true;
    }

    public TestBaseCommandsMeta meta() {
        return this.meta;
    }
}
