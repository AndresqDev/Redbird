package me.qiooip.lazarus.games.dragon.nms;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import net.minecraft.server.v1_7_R4.DamageSource;
import net.minecraft.server.v1_7_R4.EntityEnderDragon;
import net.minecraft.server.v1_7_R4.EntityPlayer;
import net.minecraft.server.v1_7_R4.GenericAttributes;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_7_R4.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;

import java.util.HashMap;
import java.util.Map;

public class EnderDragon_1_7 extends EntityEnderDragon implements EnderDragon {

    private final LootData loot;
    private final Map<String, Float> damagers;

    public EnderDragon_1_7(Location loc, LootData loot, String name, int health) {
        super(((CraftWorld) loc.getWorld()).getHandle());

        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(health);
        this.setHealth(health);

        this.persistent = true;
        this.damagers = new HashMap<>();
        this.loot = loot;

        this.setCustomName(name);
        this.setCustomNameVisible(true);

        this.setPositionRotation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());

        int x = loc.getBlockX() >> 4;
        int z = loc.getBlockZ() >> 4;

        if(loc.getWorld().isChunkLoaded(x, z)) {
            ((CraftWorld) loc.getWorld()).getHandle().addEntity(this, SpawnReason.CUSTOM);
            return;
        }

        loc.getWorld().getChunkAtAsync(x, z, (chunk) -> ((CraftWorld) loc.getWorld()).getHandle().addEntity(this, SpawnReason.CUSTOM));
    }

    @Override
    public void disable() {
        this.damagers.clear();
    }

    @Override
    public Entity getDragonBukkitEntity() {
        return this.getBukkitEntity();
    }

    @Override
    public float getDragonHealth() {
        return this.getHealth();
    }

    @Override
    public void setDragonHealth(float value) {
        this.setHealth(value);
    }

    @Override
    public float getDragonMaxHealth() {
        return this.getMaxHealth();
    }

    @Override
    public void setDragonMaxHealth(float value) {
        this.getAttributeInstance(GenericAttributes.maxHealth).setValue(value);
    }

    protected void b(int i, int j) { }

    @Override
    public boolean dealDamage(DamageSource damagesource, float amount) {
        if(damagesource.getEntity() instanceof EntityPlayer) {
            Player player = (Player) damagesource.getEntity().getBukkitEntity();
            this.damagers.put(player.getName(), this.damagers.getOrDefault(player.getName(), 0F) + amount);
        }

        return super.dealDamage(damagesource, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        Lazarus.getInstance().getEnderDragonManager().handleDragonDeath(this.damagers, this.loot);
    }
}
