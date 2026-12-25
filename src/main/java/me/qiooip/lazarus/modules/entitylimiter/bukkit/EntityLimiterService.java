package me.qiooip.lazarus.modules.entitylimiter.bukkit;

import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimiterSettings;
import me.qiooip.lazarus.modules.entitylimiter.api.EntityLimits;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class EntityLimiterService implements Listener {

    private final EntityLimiterSettings settings;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<EntityType> disabledEntities;
    private boolean listenerRegistered;

    public EntityLimiterService(EntityLimits limits, EntityLimiterSettings settings,
                                ListenerRegistrar listenerRegistrar) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        Set<EntityType> loaded = Objects.requireNonNull(limits, "limits").load();
        this.disabledEntities = loaded.isEmpty()
            ? EnumSet.noneOf(EntityType.class)
            : EnumSet.copyOf(loaded);
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.disabledEntities.clear();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onEntitySpawn(EntitySpawnEvent event) {
        if(this.disabledEntities.contains(event.getEntity().getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntitySpawn(VehicleCreateEvent event) {
        if(this.disabledEntities.contains(event.getVehicle().getType())) {
            event.getVehicle().remove();
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if(event.getSpawnReason() == SpawnReason.CUSTOM) return;

        if(this.settings.mobsSpawnOnlyFromSpawners()
            && !this.settings.isAllowedSpawnReason(event.getSpawnReason())) {
            event.setCancelled(true);
            return;
        }

        if(event.getEntity().getLocation().getChunk().getEntities().length
            > this.settings.mobLimitPerChunk()) {
            event.setCancelled(true);
        }
    }
}
