package me.qiooip.lazarus.modules.pvp.classes.items;

import org.bukkit.inventory.ItemStack;

public class BomberTntGun {

    private ItemStack item;
    private int cooldown;
    private int fuseTicks;
    private double tntVelocity;
    private double kbMaxY;
    private double kbYMultiplier;

    public ItemStack getItem() { return this.item; }
    public BomberTntGun setItem(ItemStack item) { this.item = item; return this; }
    public int getCooldown() { return this.cooldown; }
    public BomberTntGun setCooldown(int cooldown) { this.cooldown = cooldown; return this; }
    public int getFuseTicks() { return this.fuseTicks; }
    public BomberTntGun setFuseTicks(int fuseTicks) { this.fuseTicks = fuseTicks; return this; }
    public double getTntVelocity() { return this.tntVelocity; }
    public BomberTntGun setTntVelocity(double tntVelocity) { this.tntVelocity = tntVelocity; return this; }
    public double getKbMaxY() { return this.kbMaxY; }
    public BomberTntGun setKbMaxY(double kbMaxY) { this.kbMaxY = kbMaxY; return this; }
    public double getKbYMultiplier() { return this.kbYMultiplier; }
    public BomberTntGun setKbYMultiplier(double kbYMultiplier) { this.kbYMultiplier = kbYMultiplier; return this; }
}
