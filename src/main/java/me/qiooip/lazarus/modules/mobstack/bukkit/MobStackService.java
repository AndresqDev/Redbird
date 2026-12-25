package me.qiooip.lazarus.modules.mobstack.bukkit;

import me.qiooip.lazarus.modules.mobstack.api.MobStackLoggers;
import me.qiooip.lazarus.modules.mobstack.api.MobStackSettings;
import me.qiooip.lazarus.modules.mobstack.api.MobStackWorlds;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.ChunkLoadEvent;

import java.util.Objects;

public final class MobStackService implements Listener {

    private final MobStackSettings settings;
    private final MobStackLoggers loggers;
    private final MobStackWorlds worlds;
    private final ListenerRegistrar listenerRegistrar;
    private boolean started;

    public MobStackService(MobStackSettings settings, MobStackLoggers loggers,
                           MobStackWorlds worlds, ListenerRegistrar listenerRegistrar) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.loggers = Objects.requireNonNull(loggers, "loggers");
        this.worlds = Objects.requireNonNull(worlds, "worlds");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        if(!this.settings.enabled()) return;

        this.listenerRegistrar.register(this);
        this.started = true;
    }

    public void stop() {
        if(!this.started) return;

        this.worlds.worlds().forEach(world -> world.getLivingEntities().stream()
            .filter(entity -> entity instanceof Monster && entity.isCustomNameVisible())
            .forEach(LivingEntity::remove));

        this.listenerRegistrar.unregister(this);
        this.started = false;
    }

    private void unstackEntity(LivingEntity entity) {
        int stackSize = this.getAmount(entity);
        if(stackSize <= 1) return;

        String newName = ChatColor.valueOf(this.settings.colorName()) + "x" + (stackSize - 1);
        LivingEntity toSpawn = (LivingEntity) entity.getWorld().spawnEntity(entity.getLocation(),
            entity.getType());

        toSpawn.setCustomName(newName);
        toSpawn.setCustomNameVisible(true);

        if(toSpawn instanceof Ageable) {
            ((Ageable) toSpawn).setAdult();
        }
    }

    private void stackEntity(Entity stackOn, Entity toStack) {
        if(!(stackOn instanceof LivingEntity) || !(toStack instanceof LivingEntity)) return;
        if(toStack.getType() != stackOn.getType() || stackOn.isDead() || toStack.isDead()) return;

        if(!this.settings.entities().contains(stackOn.getType().name())
            || !this.settings.entities().contains(toStack.getType().name())) return;
        if(this.loggers.isCombatLogger(stackOn) || this.loggers.isCombatLogger(toStack)) return;
        if(stackOn.hasMetadata("loggerBait") || toStack.hasMetadata("loggerBait")) return;

        LivingEntity livingStackOn = (LivingEntity) stackOn;
        LivingEntity livingToStack = (LivingEntity) toStack;

        int oldAmount = this.getAmount(livingStackOn);
        int newAmount = 1;

        if(this.isStacked(livingToStack)) newAmount = this.getAmount(livingToStack);

        int finalAmount = oldAmount == 0 ? newAmount + 1 : oldAmount + newAmount;
        if(finalAmount > this.settings.maxAmount()) return;

        toStack.remove();
        String name = ChatColor.valueOf(this.settings.colorName()) + "x" + finalAmount;

        livingStackOn.setCustomName(name);
        livingStackOn.setCustomNameVisible(true);
    }

    private int getAmount(LivingEntity entity) {
        if(entity.getCustomName() == null) return 0;

        String name = ChatColor.stripColor(entity.getCustomName().replace("x", ""));
        try {
            return Integer.parseInt(name);
        } catch(NumberFormatException error) {
            return 0;
        }
    }

    private boolean isStacked(LivingEntity entity) {
        return this.getAmount(entity) != 0;
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if(event.getSpawnReason() == SpawnReason.CUSTOM) return;

        LivingEntity entity = event.getEntity();
        int radius = this.settings.radius();

        entity.getNearbyEntities(radius, radius, radius)
            .forEach(nearby -> this.stackEntity(nearby, entity));
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        Chunk chunk = event.getChunk();
        int radius = this.settings.radius();

        for(Entity entity : chunk.getEntities()) {
            entity.getNearbyEntities(radius, radius, radius)
                .forEach(nearby -> this.stackEntity(nearby, entity));
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if(event.getEntity().getType() == EntityType.PLAYER) return;
        this.unstackEntity(event.getEntity());
    }
}
