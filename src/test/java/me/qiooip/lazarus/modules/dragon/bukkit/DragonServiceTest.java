package me.qiooip.lazarus.modules.dragon.bukkit;

import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonBroadcasts;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonFactory;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonFormatter;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonMessages;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonPlayers;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonSettings;
import me.qiooip.lazarus.modules.dragon.support.FakeDragonSpawnStorage;
import me.qiooip.lazarus.modules.dragon.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.dragon.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dragon.support.TestDragonPlayer;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityCreatePortalEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InOrder;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DragonServiceTest {

    private FakeDragonSettings settings;
    private FakeDragonMessages messages;
    private FakeDragonBroadcasts broadcasts;
    private FakeDragonFormatter formatter;
    private FakeDragonFactory factory;
    private FakeDragonSpawnStorage storage;
    private FakeDragonPlayers players;
    private LootApi lootApi;
    private FakeListenerRegistrar listeners;
    private DragonService service;
    private Location spawn;

    @BeforeEach
    void setUp() {
        this.settings = new FakeDragonSettings();
        this.messages = new FakeDragonMessages();
        this.broadcasts = new FakeDragonBroadcasts();
        this.formatter = new FakeDragonFormatter();
        this.factory = new FakeDragonFactory();
        this.storage = new FakeDragonSpawnStorage();
        this.players = new FakeDragonPlayers();
        this.lootApi = mock(LootApi.class);
        this.listeners = new FakeListenerRegistrar();
        this.spawn = new Location(null, 10.5D, 64.0D, 20.5D);
        this.storage.loaded = this.spawn;
        this.service = new DragonService(this.settings, this.messages, this.broadcasts, this.formatter,
            this.factory, this.storage, this.players, () -> this.lootApi, this.listeners);
    }

    private void startService() {
        this.service.start();
    }

    private EnderDragon startDragon() {
        LootData loot = mock(LootData.class);
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(loot);
        EnderDragon dragon = mock(EnderDragon.class);
        Entity entity = mock(Entity.class);
        when(dragon.getDragonBukkitEntity()).thenReturn(entity);
        this.factory.spawned = dragon;
        this.service.startEnderDragon(mock(CommandSender.class));
        this.broadcasts.messages.clear();
        return dragon;
    }

    @Test
    void startLoadsSpawnRegistersFactoryAndListener() {
        this.startService();

        assertEquals(1, this.storage.loadCalls);
        assertEquals(1, this.factory.registerCalls);
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertSame(this.spawn, this.service.getSpawnLocation());
        assertFalse(this.service.isActive());
    }

    @Test
    void startStorageFailureDoesNotRegisterFactoryOrListenerAndStopDoesNotUnregister() {
        this.storage.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertEquals(1, this.storage.loadCalls);
        assertEquals(0, this.factory.registerCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startFactoryFailureDoesNotRegisterListenerAndStopDoesNotUnregister() {
        this.factory.registerFailure = new IllegalStateException("register failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertEquals(1, this.factory.registerCalls);
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void startListenerFailureDoesNotMarkListenerRegisteredAndStopDoesNotUnregister() {
        this.listeners.failOnRegisterCall = 0;

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void stopStopsActiveDragonWithRemoveEntityAndUnregistersListenerOnce() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        Entity entity = dragon.getDragonBukkitEntity();

        this.service.stop();

        verify(entity).remove();
        verify(dragon).disable();
        assertFalse(this.service.isActive());
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertSame(this.spawn, this.service.getSpawnLocation());

        this.service.stop();

        verify(entity, times(1)).remove();
        verify(dragon, times(1)).disable();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopWithoutActiveDragonOnlyUnregistersListener() {
        this.startService();

        this.service.stop();
        this.service.stop();

        assertEquals(1, this.listeners.registered.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void startEnderDragonWithoutSpawnSendsSpawnNotSetAndDoesNotFetchLoot() {
        this.storage.loaded = null;
        this.startService();
        TestConsoleSender sender = new TestConsoleSender();

        this.service.startEnderDragon(sender);

        assertEquals(Collections.singletonList("PSPAWN_NOT_SET"), sender.getMessages());
        verify(this.lootApi, never()).getLootByName(any());
        assertTrue(this.factory.spawnLocations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertFalse(this.service.isActive());
    }

    @Test
    void startEnderDragonSpawnsWithLootSettingsAndFormatsStartedLines() {
        this.startService();
        LootData loot = mock(LootData.class);
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(loot);
        EnderDragon dragon = mock(EnderDragon.class);
        this.factory.spawned = dragon;
        this.messages.startedLines = Arrays.asList("LINE1 <world> <x>", "LINE2");
        TestConsoleSender sender = new TestConsoleSender();

        this.service.startEnderDragon(sender);

        assertEquals(Collections.singletonList(this.spawn), this.factory.spawnLocations);
        assertEquals(Collections.singletonList(loot), this.factory.spawnLoots);
        assertEquals(Collections.singletonList("DragonName"), this.factory.spawnNames);
        assertEquals(Collections.singletonList(600), this.factory.spawnHealths);
        assertEquals(Arrays.asList(this.spawn, this.spawn), this.formatter.spawnLocations);
        assertEquals(Arrays.asList("LINE1 <world> <x>", "LINE2"), this.formatter.spawnMessages);
        assertEquals(Arrays.asList("F:LINE1 <world> <x>", "F:LINE2"), this.broadcasts.messages);
        assertTrue(sender.getMessages().isEmpty());
        assertTrue(this.service.isActive());
    }

    @Test
    void startEnderDragonReadsSettingsLiveAndPropagatesFactoryFailureWithoutBroadcast() {
        this.startService();
        when(this.lootApi.getLootByName("EnderDragon")).thenReturn(mock(LootData.class));
        this.settings.name = "Changed";
        this.settings.health = 42;
        this.factory.spawnFailure = new IllegalStateException("spawn failed");

        assertThrows(IllegalStateException.class, () -> this.service.startEnderDragon(new TestConsoleSender()));

        assertEquals(Collections.singletonList("Changed"), this.factory.spawnNames);
        assertEquals(Collections.singletonList(42), this.factory.spawnHealths);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertFalse(this.service.isActive());
    }

    @Test
    void stopEnderDragonRespectsRemoveFlagAndDisablesEntity() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        Entity entity = dragon.getDragonBukkitEntity();

        this.service.stopEnderDragon(false);

        verify(entity, never()).remove();
        verify(dragon).disable();
        assertFalse(this.service.isActive());
        assertThrows(NullPointerException.class, () -> this.service.stopEnderDragon(false));
    }

    @Test
    void changeDragonHealthRaisesMaxOnlyWhenLowerAndAlwaysSetsHealth() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        when(dragon.getDragonMaxHealth()).thenReturn(600.0F);

        this.service.changeDragonHealth(700);

        InOrder order = inOrder(dragon);
        order.verify(dragon).setDragonMaxHealth(700.0F);
        order.verify(dragon).setDragonHealth(700.0F);

        this.service.changeDragonHealth(600);
        this.service.changeDragonHealth(-5);

        verify(dragon, times(1)).setDragonMaxHealth(anyFloat());
        verify(dragon).setDragonHealth(600.0F);
        verify(dragon).setDragonHealth(-5.0F);
    }

    @Test
    void changeDragonHealthStrictlyLowerThanAmountUpdatesMax() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        when(dragon.getDragonMaxHealth()).thenReturn(599.9F);

        this.service.changeDragonHealth(600);

        verify(dragon).setDragonMaxHealth(600.0F);
        verify(dragon).setDragonHealth(600.0F);
    }

    @Test
    void setSpawnLocationStoresPlayerLocationAndSavesIt() {
        this.startService();
        TestDragonPlayer player = new TestDragonPlayer("Player")
            .location(new Location(null, 1.25D, 2.0D, 3.75D));

        this.service.setSpawnLocation(player.asPlayer());

        Location saved = this.service.getSpawnLocation();
        assertEquals(1, this.storage.saveCalls);
        assertSame(saved, this.storage.saved);
        assertEquals(1.25D, saved.getX());
        assertEquals(2.0D, saved.getY());
        assertEquals(3.75D, saved.getZ());
    }

    @Test
    void setSpawnLocationUpdatesSpawnBeforeStorageFailure() {
        this.startService();
        this.storage.saveFailure = new IllegalStateException("save failed");
        TestDragonPlayer player = new TestDragonPlayer("Player")
            .location(new Location(null, 5.5D, 6.0D, 7.5D));

        assertThrows(IllegalStateException.class, () -> this.service.setSpawnLocation(player.asPlayer()));

        assertEquals(5, this.service.getSpawnLocation().getBlockX());
        assertEquals(6, this.service.getSpawnLocation().getBlockY());
        assertEquals(7, this.service.getSpawnLocation().getBlockZ());
    }

    @Test
    void teleportToDragonTeleportsPlayerToBukkitEntity() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        TestDragonPlayer player = new TestDragonPlayer("Player");

        this.service.teleportToDragon(player.asPlayer());

        assertEquals(Collections.singletonList(dragon.getDragonBukkitEntity()), player.teleportedEntities());
    }

    @Test
    void getScoreboardEntryTruncatesHealthAndMaxHealth() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        when(dragon.getDragonHealth()).thenReturn(12.9F);
        when(dragon.getDragonMaxHealth()).thenReturn(600.7F);

        assertEquals("12/600", this.service.getScoreboardEntry());

        when(dragon.getDragonHealth()).thenReturn(-1.9F);
        when(dragon.getDragonMaxHealth()).thenReturn(-2.1F);
        assertEquals("-1/-2", this.service.getScoreboardEntry());
    }

    @Test
    void handleDragonDeathBroadcastsTopThreeRewardsWinnerAndStopsWithoutRemoving() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        Entity entity = dragon.getDragonBukkitEntity();
        Player playerA = mock(Player.class);
        Player playerB = mock(Player.class);
        Player playerC = mock(Player.class);
        Player playerD = mock(Player.class);
        this.players.players.put("A", playerA);
        this.players.players.put("B", playerB);
        this.players.players.put("C", playerC);
        this.players.players.put("D", playerD);
        Map<String, Float> damagers = new LinkedHashMap<>();
        damagers.put("A", 10.9F);
        damagers.put("D", 5.0F);
        damagers.put("C", 20.5F);
        damagers.put("B", 30.2F);
        this.messages.endedLines = Collections.singletonList(
            "K=<killer>|1=<damager1>|2=<damager2>|3=<damager3>");
        LootData loot = mock(LootData.class);

        this.service.handleDragonDeath(damagers, loot);

        assertEquals(Collections.singletonList("B"), this.players.requested);
        assertEquals(Collections.singletonList(
            "K=B|1=DAMAGER B:30|2=DAMAGER C:20|3=DAMAGER A:10"), this.broadcasts.messages);
        verify(loot).handleRewards(playerB);
        verify(entity, never()).remove();
        verify(dragon).disable();
        assertFalse(this.service.isActive());
    }

    @Test
    void handleDragonDeathPreservesTieOrderAndFillsMissingDamagersWithEmptyStrings() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        this.messages.endedLines = Collections.singletonList(
            "K=<killer>|1=<damager1>|2=<damager2>|3=<damager3>");
        Map<String, Float> damagers = new LinkedHashMap<>();
        damagers.put("X", 1.9F);
        damagers.put("Y", 1.9F);

        this.service.handleDragonDeath(damagers, mock(LootData.class));

        assertEquals(Collections.singletonList(
            "K=X|1=DAMAGER X:1|2=DAMAGER Y:1|3="), this.broadcasts.messages);
        verify(dragon).disable();
    }

    @Test
    void handleDragonDeathWithNoDamagersThrowsOnNullKillerBeforeStopping() {
        this.startService();
        EnderDragon dragon = this.startDragon();

        assertThrows(NullPointerException.class,
            () -> this.service.handleDragonDeath(Collections.emptyMap(), mock(LootData.class)));

        verify(dragon, never()).disable();
        verify(dragon.getDragonBukkitEntity(), never()).remove();
        assertTrue(this.service.isActive());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void handleDragonDeathWithEmptyEndedLinesAndEmptyDamagersSkipsRewardAndStops() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        this.messages.endedLines = Collections.emptyList();
        LootData loot = mock(LootData.class);

        this.service.handleDragonDeath(Collections.emptyMap(), loot);

        verify(loot, never()).handleRewards(any());
        verify(dragon).disable();
        assertFalse(this.service.isActive());
    }

    @Test
    void handleDragonDeathWithNullLootThrowsBeforeStopping() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        this.messages.endedLines = Collections.emptyList();
        Map<String, Float> damagers = Collections.singletonMap("A", 1.0F);

        assertThrows(NullPointerException.class, () -> this.service.handleDragonDeath(damagers, null));

        verify(dragon, never()).disable();
        assertTrue(this.service.isActive());
    }

    @Test
    void onEntityCreatePortalCancelsOnlyEnderDragonEnderPortals() {
        EntityCreatePortalEvent matching = portalEvent(EntityType.ENDER_DRAGON, PortalType.ENDER);
        this.service.onEntityCreatePortal(matching);
        assertTrue(matching.isCancelled());

        EntityCreatePortalEvent wrongEntity = portalEvent(EntityType.ZOMBIE, PortalType.ENDER);
        this.service.onEntityCreatePortal(wrongEntity);
        assertFalse(wrongEntity.isCancelled());

        EntityCreatePortalEvent wrongPortal = portalEvent(EntityType.ENDER_DRAGON, PortalType.CUSTOM);
        this.service.onEntityCreatePortal(wrongPortal);
        assertFalse(wrongPortal.isCancelled());
    }

    private static EntityCreatePortalEvent portalEvent(EntityType type, PortalType portalType) {
        LivingEntity entity = mock(LivingEntity.class);
        when(entity.getType()).thenReturn(type);
        return new EntityCreatePortalEvent(entity, Collections.emptyList(), portalType);
    }

    @Test
    void onChunkUnloadCancelsOnlyMatchingChunkOfActiveDragon() {
        this.startService();
        ChunkUnloadEvent matching = chunkUnloadEvent(2, -2);
        this.service.onChunkUnload(matching);
        assertFalse(matching.isCancelled());

        EnderDragon dragon = this.startDragon();
        Entity entity = dragon.getDragonBukkitEntity();
        when(entity.getLocation()).thenReturn(new Location(null, 32.5D, 64.0D, -17.2D));

        ChunkUnloadEvent unload = chunkUnloadEvent(2, -2);
        this.service.onChunkUnload(unload);
        assertTrue(unload.isCancelled());

        ChunkUnloadEvent otherX = chunkUnloadEvent(3, -2);
        this.service.onChunkUnload(otherX);
        assertFalse(otherX.isCancelled());

        ChunkUnloadEvent otherZ = chunkUnloadEvent(2, -3);
        this.service.onChunkUnload(otherZ);
        assertFalse(otherZ.isCancelled());
    }

    @Test
    void onChunkUnloadHandlesNegativeCoordinatesWithFloorShift() {
        this.startService();
        EnderDragon dragon = this.startDragon();
        Entity entity = dragon.getDragonBukkitEntity();
        when(entity.getLocation()).thenReturn(new Location(null, -16.0D, 64.0D, 15.99D));

        ChunkUnloadEvent wrong = chunkUnloadEvent(0, 0);
        this.service.onChunkUnload(wrong);
        assertFalse(wrong.isCancelled());

        ChunkUnloadEvent right = chunkUnloadEvent(-1, 0);
        this.service.onChunkUnload(right);
        assertTrue(right.isCancelled());
    }

    private static ChunkUnloadEvent chunkUnloadEvent(int x, int z) {
        Chunk chunk = mock(Chunk.class);
        World world = mock(World.class);
        when(chunk.getWorld()).thenReturn(world);
        when(chunk.getX()).thenReturn(x);
        when(chunk.getZ()).thenReturn(z);
        return new ChunkUnloadEvent(chunk);
    }
}
