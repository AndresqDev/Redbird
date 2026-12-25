package me.qiooip.lazarus.modules.mobstack.bukkit;

import me.qiooip.lazarus.modules.mobstack.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackLoggers;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackSettings;
import me.qiooip.lazarus.modules.mobstack.support.FakeMobStackWorlds;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MobStackServiceTest {

    private FakeMobStackSettings settings;
    private FakeMobStackLoggers loggers;
    private FakeMobStackWorlds worlds;
    private FakeListenerRegistrar listeners;
    private MobStackService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeMobStackSettings();
        this.settings.entities.add("COW");
        this.loggers = new FakeMobStackLoggers();
        this.worlds = new FakeMobStackWorlds();
        this.listeners = new FakeListenerRegistrar();
        this.service = new MobStackService(this.settings, this.loggers, this.worlds,
            this.listeners);
    }

    @Test
    void disabledModeDoesNotRegisterOrCleanup() {
        this.settings.enabled = false;
        World world = mock(World.class);
        this.worlds.worlds.add(world);
        this.service.start();
        this.service.stop();
        assertTrue(this.listeners.registered.isEmpty());
        verify(world, never()).getLivingEntities();
    }

    @Test
    void startRegistersAndStopRemovesVisibleMonstersAndUnregistersOnce() {
        World world = mock(World.class);
        Monster visible = mock(Monster.class);
        Monster hidden = mock(Monster.class);
        LivingEntity animal = mock(LivingEntity.class);
        when(visible.isCustomNameVisible()).thenReturn(true);
        when(hidden.isCustomNameVisible()).thenReturn(false);
        when(animal.isCustomNameVisible()).thenReturn(true);
        when(world.getLivingEntities()).thenReturn(Arrays.asList(visible, hidden, animal));
        this.worlds.worlds.add(world);

        this.service.start();
        assertTrue(this.listeners.registered.contains(this.service));
        this.service.stop();
        verify(visible).remove();
        verify(hidden, never()).remove();
        verify(animal, never()).remove();
        assertTrue(this.listeners.unregistered.contains(this.service));
        this.service.stop();
        verify(world, org.mockito.Mockito.times(1)).getLivingEntities();
        assertTrue(this.listeners.unregistered.size() == 1);
    }

    @Test
    void eventAnnotationsMatchLegacyContract() throws Exception {
        EventHandler spawn = MobStackService.class.getMethod("onCreatureSpawn",
            CreatureSpawnEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(spawn);
        assertTrue(spawn.ignoreCancelled());
        assertTrue(spawn.priority() == EventPriority.NORMAL);
        EventHandler chunk = MobStackService.class.getMethod("onChunkLoad",
            ChunkLoadEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(chunk);
        assertTrue(!chunk.ignoreCancelled());
        assertTrue(chunk.priority() == EventPriority.NORMAL);
        EventHandler death = MobStackService.class.getMethod("onEntityDeath",
            EntityDeathEvent.class).getAnnotation(EventHandler.class);
        assertNotNull(death);
        assertTrue(!death.ignoreCancelled());
        assertTrue(death.priority() == EventPriority.NORMAL);
    }

    private static LivingEntity cow(EntityType type) {
        LivingEntity entity = mock(LivingEntity.class);
        when(entity.getType()).thenReturn(type);
        return entity;
    }

    @Test
    void creatureSpawnIgnoresCustomReasonAndStacksNearbyIntoOneWithRedName() {
        LivingEntity existing = cow(EntityType.COW);
        LivingEntity spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        CreatureSpawnEvent custom = mock(CreatureSpawnEvent.class);
        when(custom.getSpawnReason()).thenReturn(SpawnReason.CUSTOM);
        when(custom.getEntity()).thenReturn(spawned);
        this.service.onCreatureSpawn(custom);
        verify(spawned, never()).remove();

        CreatureSpawnEvent natural = mock(CreatureSpawnEvent.class);
        when(natural.getSpawnReason()).thenReturn(SpawnReason.NATURAL);
        when(natural.getEntity()).thenReturn(spawned);
        this.service.onCreatureSpawn(natural);
        verify(spawned).remove();
        verify(existing).setCustomName("§cx2");
        verify(existing).setCustomNameVisible(true);
    }

    @Test
    void stackingGuardsSkipWrongTypeDisabledDeadLoggerBaitAndLogger() {
        LivingEntity existing = cow(EntityType.COW);
        LivingEntity spawned = cow(EntityType.PIG);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.invokeSpawn(spawned);
        verify(spawned, never()).remove();

        spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        when(existing.isDead()).thenReturn(true);
        this.invokeSpawn(spawned);
        verify(spawned, never()).remove();
        when(existing.isDead()).thenReturn(false);

        this.settings.entities.clear();
        spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.invokeSpawn(spawned);
        verify(spawned, never()).remove();
        this.settings.entities.add("COW");

        this.loggers.loggers.add(existing);
        spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.invokeSpawn(spawned);
        verify(spawned, never()).remove();
        this.loggers.loggers.remove(existing);

        when(existing.hasMetadata("loggerBait")).thenReturn(true);
        spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.invokeSpawn(spawned);
        verify(spawned, never()).remove();
    }

    private void invokeSpawn(LivingEntity entity) {
        CreatureSpawnEvent event = mock(CreatureSpawnEvent.class);
        when(event.getSpawnReason()).thenReturn(SpawnReason.NATURAL);
        when(event.getEntity()).thenReturn(entity);
        this.service.onCreatureSpawn(event);
    }

    @Test
    void stackingExistingCountsCombinesBothAmountsAndRespectsMax() {
        LivingEntity existing = cow(EntityType.COW);
        LivingEntity spawned = cow(EntityType.COW);
        when(existing.getCustomName()).thenReturn("§cx2");
        when(spawned.getCustomName()).thenReturn("§cx3");
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.settings.maxAmount = 6;
        this.invokeSpawn(spawned);
        verify(spawned).remove();
        verify(existing).setCustomName("§cx5");

        LivingEntity existingTooBig = cow(EntityType.COW);
        when(existingTooBig.getCustomName()).thenReturn("§cx5");
        LivingEntity spawnedTooBig = cow(EntityType.COW);
        when(spawnedTooBig.getCustomName()).thenReturn("§cx2");
        when(spawnedTooBig.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existingTooBig));
        this.invokeSpawn(spawnedTooBig);
        verify(spawnedTooBig, never()).remove();
        verify(existingTooBig, never()).setCustomName(any());
    }

    @Test
    void invalidCustomNameCountsAsZero() {
        LivingEntity existing = cow(EntityType.COW);
        when(existing.getCustomName()).thenReturn("§cnotanumber");
        LivingEntity spawned = cow(EntityType.COW);
        when(spawned.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(existing));
        this.invokeSpawn(spawned);
        verify(spawned).remove();
        verify(existing).setCustomName("§cx2");
    }

    @Test
    void entityDeathUnstacksIntoNewEntityWithDecrementedNameAndAdultAgeable() {
        Ageable cow = mock(Ageable.class);
        when(cow.getType()).thenReturn(EntityType.COW);
        when(cow.getCustomName()).thenReturn("§cx3");
        World world = mock(World.class);
        Location location = mock(Location.class);
        Ageable spawned = mock(Ageable.class);
        when(cow.getWorld()).thenReturn(world);
        when(cow.getLocation()).thenReturn(location);
        when(world.spawnEntity(location, EntityType.COW)).thenReturn(spawned);
        EntityDeathEvent event = mock(EntityDeathEvent.class);
        when(event.getEntity()).thenReturn(cow);

        this.service.onEntityDeath(event);

        verify(spawned).setCustomName("§cx2");
        verify(spawned).setCustomNameVisible(true);
        verify(spawned).setAdult();
    }

    @Test
    void entityDeathSkipsPlayersAndStackSizeOneOrNoName() {
        Player player = mock(Player.class);
        when(player.getType()).thenReturn(EntityType.PLAYER);
        EntityDeathEvent playerDeath = mock(EntityDeathEvent.class);
        when(playerDeath.getEntity()).thenReturn(player);
        this.service.onEntityDeath(playerDeath);
        verify(player, never()).getWorld();

        LivingEntity cow = cow(EntityType.COW);
        when(cow.getCustomName()).thenReturn("§cx1");
        EntityDeathEvent one = mock(EntityDeathEvent.class);
        when(one.getEntity()).thenReturn(cow);
        this.service.onEntityDeath(one);
        verify(cow, never()).getWorld();

        LivingEntity unnamed = cow(EntityType.COW);
        EntityDeathEvent none = mock(EntityDeathEvent.class);
        when(none.getEntity()).thenReturn(unnamed);
        this.service.onEntityDeath(none);
        verify(unnamed, never()).getWorld();
    }

    @Test
    void chunkLoadStacksEachEntityWithNearby() {
        Chunk chunk = mock(Chunk.class);
        LivingEntity first = cow(EntityType.COW);
        LivingEntity second = cow(EntityType.COW);
        when(first.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.singletonList(second));
        when(second.getNearbyEntities(15, 15, 15))
            .thenReturn(Collections.emptyList());
        when(chunk.getEntities()).thenReturn(new Entity[] { first, second });
        ChunkLoadEvent event = mock(ChunkLoadEvent.class);
        when(event.getChunk()).thenReturn(chunk);

        this.service.onChunkLoad(event);

        verify(first).remove();
        verify(second).setCustomName("§cx2");
    }
}
