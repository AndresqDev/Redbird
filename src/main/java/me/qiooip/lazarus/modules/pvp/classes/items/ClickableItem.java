package me.qiooip.lazarus.modules.pvp.classes.items;

import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;

public class ClickableItem {

    private ItemStack item;
    private PotionEffect potionEffect;
    private int cooldown;

    public ItemStack getItem() { return this.item; }
    public void setItem(ItemStack item) { this.item = item; }
    public PotionEffect getPotionEffect() { return this.potionEffect; }
    public void setPotionEffect(PotionEffect potionEffect) { this.potionEffect = potionEffect; }
    public int getCooldown() { return this.cooldown; }
    public void setCooldown(int cooldown) { this.cooldown = cooldown; }
}
