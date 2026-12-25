package me.qiooip.lazarus.modules.entitylimiter.bukkit;

import me.qiooip.lazarus.modules.entitylimiter.support.FakeEntityLimiterSettings;
import me.qiooip.lazarus.modules.entitylimiter.support.FakeEntityLimits;
import me.qiooip.lazarus.modules.entitylimiter.support.FakeListenerRegistrar;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EntityLimiterServiceTest {

    private FakeEntityLimits limits;
    private FakeEntityLimiterSettings settings;
    private FakeListenerRegistrar listeners;
    private EntityLimiterService service;

    @BeforeEach
    void setUp() {
        this.limits = new FakeEntityLimits();
        this.settings = new FakeEntityLimiterSettings();
        this.listeners = new FakeListenerRegistrar();
        this.service = new EntityLimiterService(this.limits, this.settings, this.listeners);
    }

    @Test
    void constructorLoadsOnceAndStartStopRegistersAndClearsDisabledEntities() {
        EntityLimitsFake();
        EntitySpawnEvent event = entitySpawn(EntityType.CHICKEN);
        this.service.onEntitySpawn(event);
        assertTrue(event.isCancelled());

        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        EntitySpawnEvent afterStop = entitySpawn(EntityType.CHICKEN);
        this.service.onEntitySpawn(afterStop);
        assertFalse(afterStop.isCancelled());
    }

    private void EntityLimitsFake() {
        FakeEntityLimits fresh = new FakeEntityLimits();
        fresh.disabled.add(EntityType.CHICKEN);
        this.service = new EntityLimiterService(fresh, this.settings, this.listeners);
        assertEquals(1, fresh.loadCalls);
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        assertHandler("onEntitySpawn", EntitySpawnEvent.class, true);
        assertHandler("onEntitySpawn", VehicleCreateEvent.class, false);
        assertHandler("onCreatureSpawn", CreatureSpawnEvent.class, true);
    }

    private void assertHandler(String name, Class<?> parameter, boolean ignoreCancelled)
        throws Exception {
        EventHandler handler = null;
        for(java.lang.reflect.Method method : EntityLimiterService.class.getMethods()) {
            if(method.getName().equals(name) && method.getParameterCount() == 1
                && method.getParameterTypes()[0] == parameter) {
                handler = method.getAnnotation(EventHandler.class);
            }
        }
        assertNotNull(handler);
        assertEquals(ignoreCancelled, handler.ignoreCancelled());
        assertEquals(EventPriority.LOWEST, handler.priority());
    }

    private static EntitySpawnEvent entitySpawn(EntityType type) {
        Entity entity = mock(Entity.class);
        when(entity.getType()).thenReturn(type);
        EntitySpawnEvent event = mock(EntitySpawnEvent.class);
        when(event.getEntity()).thenReturn(entity);
        return event;
    }

    @Test
    void entitySpawnCancelsOnlyDisabledTypes() {
        this.limits.disabled.add(EntityType.CHICKEN);
        this.service = new EntityLimiterService(this.limits, this.settings, this.listeners);

        EntitySpawnEvent denied = entitySpawn(EntityType.CHICKEN);
        this.service.onEntitySpawn(denied);
        verify(denied).setCancelled(true);

        EntitySpawnEvent allowed = entitySpawn(EntityType.COW);
        this.service.onEntitySpawn(allowed);
        verify(allowed, never()).setCancelled(true);
    }

    @Test
    void vehicleCreateRemovesOnlyDisabledVehicleTypes() {
        this.limits.disabled.add(EntityType.BOAT);
        this.service = new EntityLimiterService(this.limits, this.settings, this.listeners);
        Vehicle boat = mock(Vehicle.class);
        when(boat.getType()).thenReturn(EntityType.BOAT);
        VehicleCreateEvent denied = mock(VehicleCreateEvent.class);
        when(denied.getVehicle()).thenReturn(boat);

        this.service.onEntitySpawn(denied);
        verify(boat).remove();

        Vehicle cart = mock(Vehicle.class);
        when(cart.getType()).thenReturn(EntityType.MINECART);
        VehicleCreateEvent allowed = mock(VehicleCreateEvent.class);
        when(allowed.getVehicle()).thenReturn(cart);
        this.service.onEntitySpawn(allowed);
        verify(cart, never()).remove();
    }

    @Test
    void creatureSpawnSkipsCustomReason() {
        this.settings.spawnOnlyFromSpawners = true;
        this.settings.mobLimitPerChunk = 0;
        CreatureSpawnEvent event = creatureSpawn(SpawnReason.CUSTOM, 100);
        this.service.onCreatureSpawn(event);
        verify(event, never()).setCancelled(true);
    }

    @Test
    void creatureSpawnBlocksDisallowedReasonWhenSpawnersOnly() {
        this.settings.spawnOnlyFromSpawners = true;
        CreatureSpawnEvent denied = creatureSpawn(SpawnReason.NATURAL, 1);
        this.service.onCreatureSpawn(denied);
        verify(denied).setCancelled(true);

        this.settings.allowedReasons.add(SpawnReason.NATURAL);
        CreatureSpawnEvent allowed = creatureSpawn(SpawnReason.NATURAL, 1);
        this.service.onCreatureSpawn(allowed);
        verify(allowed, never()).setCancelled(true);
    }

    @Test
    void creatureSpawnBlocksWhenChunkEntityCountExceedsLimit() {
        this.settings.mobLimitPerChunk = 2;
        CreatureSpawnEvent denied = creatureSpawn(SpawnReason.SPAWNER, 3);
        this.service.onCreatureSpawn(denied);
        verify(denied).setCancelled(true);

        CreatureSpawnEvent atLimit = creatureSpawn(SpawnReason.SPAWNER, 2);
        this.service.onCreatureSpawn(atLimit);
        verify(atLimit, never()).setCancelled(true);
    }

    private static CreatureSpawnEvent creatureSpawn(SpawnReason reason, int entitiesInChunk) {
        LivingEntity entity = mock(LivingEntity.class);
        Location location = mock(Location.class);
        Chunk chunk = mock(Chunk.class);
        Entity[] entities = new Entity[entitiesInChunk];
        when(location.getChunk()).thenReturn(chunk);
        when(chunk.getEntities()).thenReturn(entities);
        when(entity.getLocation()).thenReturn(location);
        CreatureSpawnEvent event = mock(CreatureSpawnEvent.class);
        when(event.getEntity()).thenReturn(entity);
        when(event.getSpawnReason()).thenReturn(reason);
        return event;
    }
}
