package me.qiooip.lazarus.modules.border.bukkit;

import me.qiooip.lazarus.modules.border.api.BorderMessage;
import me.qiooip.lazarus.modules.border.support.FakeBorderMessages;
import me.qiooip.lazarus.modules.border.support.FakeBorderSettings;
import me.qiooip.lazarus.modules.border.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.border.support.TestBorderPlayer;
import me.qiooip.lazarus.modules.border.support.TestBorderWorld;
import me.qiooip.lazarus.modules.border.support.TestBukkitServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.TravelAgent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BorderServiceTest {

    private FakeBorderSettings settings;
    private FakeBorderMessages messages;
    private FakeListenerRegistrar listeners;
    private BorderService service;
    private TestBorderWorld normal;
    private TestBorderWorld nether;
    private TestBorderPlayer player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeBorderSettings();
        this.messages = new FakeBorderMessages();
        this.listeners = new FakeListenerRegistrar();
        this.service = new BorderService(this.settings, this.messages, this.listeners);
        this.normal = new TestBorderWorld(World.Environment.NORMAL);
        this.nether = new TestBorderWorld(World.Environment.NETHER);
        this.player = new TestBorderPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        BorderService failed = new BorderService(this.settings, this.messages, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void creatureSpawnUsesBlockCoordinatesAndWorldEnvironmentBorder() {
        LivingEntity insideEntity = mock(LivingEntity.class);
        when(insideEntity.getLocation()).thenReturn(this.normal.location(100.9, 64, -100.9));
        CreatureSpawnEvent insideBoundary = new CreatureSpawnEvent(insideEntity, CreatureSpawnEvent.SpawnReason.NATURAL);
        assertEquals(-101, insideBoundary.getLocation().getBlockZ());
        this.service.onCreatureSpawn(insideBoundary);
        assertTrue(insideBoundary.isCancelled());
        assertTrue(this.player.messages().isEmpty());

        LivingEntity insideEntity2 = mock(LivingEntity.class);
        when(insideEntity2.getLocation()).thenReturn(this.normal.location(100.9, 64, 100.9));
        CreatureSpawnEvent inside = new CreatureSpawnEvent(insideEntity2, CreatureSpawnEvent.SpawnReason.NATURAL);
        this.service.onCreatureSpawn(inside);
        assertFalse(inside.isCancelled());

        LivingEntity netherEntity = mock(LivingEntity.class);
        when(netherEntity.getLocation()).thenReturn(this.nether.location(60, 64, 0));
        CreatureSpawnEvent netherOutside = new CreatureSpawnEvent(netherEntity,
            CreatureSpawnEvent.SpawnReason.NATURAL);
        this.service.onCreatureSpawn(netherOutside);
        assertTrue(netherOutside.isCancelled());
    }

    @Test
    void blockPlaceAndBreakInsideAllowedOutsideCancelledWithMessages() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Block insideBlock = mock(Block.class);
            when(insideBlock.getLocation()).thenReturn(this.normal.location(100, 64, -100));
            Block outsideBlock = mock(Block.class);
            when(outsideBlock.getLocation()).thenReturn(this.normal.location(101, 64, 0));

            BlockPlaceEvent insidePlace = new BlockPlaceEvent(insideBlock, mock(BlockState.class), insideBlock,
                mock(ItemStack.class), this.player.asPlayer(), true);
            this.service.onBlockPlace(insidePlace);
            assertFalse(insidePlace.isCancelled());
            assertTrue(this.player.messages().isEmpty());

            BlockPlaceEvent outsidePlace = new BlockPlaceEvent(outsideBlock, mock(BlockState.class), outsideBlock,
                mock(ItemStack.class), this.player.asPlayer(), true);
            this.service.onBlockPlace(outsidePlace);
            assertTrue(outsidePlace.isCancelled());
            assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_BLOCK_PLACE_DENY),
                this.player.messages());
            this.player.clearMessages();

            BlockBreakEvent insideBreak = new BlockBreakEvent(insideBlock, this.player.asPlayer());
            this.service.onBlockBreak(insideBreak);
            assertFalse(insideBreak.isCancelled());
            assertTrue(this.player.messages().isEmpty());

            BlockBreakEvent outsideBreak = new BlockBreakEvent(outsideBlock, this.player.asPlayer());
            this.service.onBlockBreak(outsideBreak);
            assertTrue(outsideBreak.isCancelled());
            assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_BLOCK_BREAK_DENY),
                this.player.messages());
        }
    }

    @Test
    void bucketsInsideAllowedOutsideCancelledWithMessages() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Block insideBlock = mock(Block.class);
            when(insideBlock.getLocation()).thenReturn(this.normal.location(10, 64, 10));
            Block outsideBlock = mock(Block.class);
            when(outsideBlock.getLocation()).thenReturn(this.normal.location(-101, 64, 0));
            ItemStack item = mock(ItemStack.class);

            PlayerBucketFillEvent insideFill = new PlayerBucketFillEvent(this.player.asPlayer(), insideBlock,
                BlockFace.UP, Material.WATER_BUCKET, item);
            this.service.onBucketFill(insideFill);
            assertFalse(insideFill.isCancelled());
            assertTrue(this.player.messages().isEmpty());

            PlayerBucketFillEvent outsideFill = new PlayerBucketFillEvent(this.player.asPlayer(), outsideBlock,
                BlockFace.UP, Material.WATER_BUCKET, item);
            this.service.onBucketFill(outsideFill);
            assertTrue(outsideFill.isCancelled());
            assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_BUCKET_FILL_DENY),
                this.player.messages());
            this.player.clearMessages();

            PlayerBucketEmptyEvent insideEmpty = new PlayerBucketEmptyEvent(this.player.asPlayer(), insideBlock,
                BlockFace.UP, Material.WATER_BUCKET, item);
            this.service.onBucketEmpty(insideEmpty);
            assertFalse(insideEmpty.isCancelled());

            PlayerBucketEmptyEvent outsideEmpty = new PlayerBucketEmptyEvent(this.player.asPlayer(), outsideBlock,
                BlockFace.UP, Material.WATER_BUCKET, item);
            this.service.onBucketEmpty(outsideEmpty);
            assertTrue(outsideEmpty.isCancelled());
            assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_BUCKET_EMPTY_DENY),
                this.player.messages());
        }
    }

    @Test
    void portalOutsideCancelsInsideAllowed() {
        TravelAgent agent = mock(TravelAgent.class);
        Location inside = this.normal.location(10, 64, 10);
        Location outside = this.normal.location(150, 64, 0);
        PlayerPortalEvent allowed = new PlayerPortalEvent(this.player.asPlayer(), inside, inside, agent);
        this.service.onPlayerPortal(allowed);
        assertFalse(allowed.isCancelled());

        PlayerPortalEvent denied = new PlayerPortalEvent(this.player.asPlayer(), inside, outside, agent);
        this.service.onPlayerPortal(denied);
        assertTrue(denied.isCancelled());
        assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_TELEPORT_DENY),
            this.player.messages());
    }

    @Test
    void teleportInsideToOutsideCancelsAndInsideOrOutsideToInsideAllows() {
        Location inside = this.normal.location(10, 64, 10);
        Location outside = this.normal.location(150, 64, 0);
        PlayerTeleportEvent allowedInside = new PlayerTeleportEvent(this.player.asPlayer(), inside, inside,
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(allowedInside);
        assertFalse(allowedInside.isCancelled());

        PlayerTeleportEvent allowedOutsideIn = new PlayerTeleportEvent(this.player.asPlayer(), outside, inside,
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(allowedOutsideIn);
        assertFalse(allowedOutsideIn.isCancelled());

        PlayerTeleportEvent denied = new PlayerTeleportEvent(this.player.asPlayer(), inside, outside,
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(denied);
        assertTrue(denied.isCancelled());
        assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_TELEPORT_DENY),
            this.player.messages());
    }

    @Test
    void teleportOutsideToOutsideClampsFromLocationOnXOrZAxis() {
        PlayerTeleportEvent positiveX = new PlayerTeleportEvent(this.player.asPlayer(),
            this.normal.location(200, 64, 10), this.normal.location(300, 70, 300),
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(positiveX);
        assertFalse(positiveX.isCancelled());
        assertEquals(99.0D, positiveX.getTo().getX());
        assertEquals(64.0D, positiveX.getTo().getY());
        assertEquals(10.0D, positiveX.getTo().getZ());

        PlayerTeleportEvent negativeX = new PlayerTeleportEvent(this.player.asPlayer(),
            this.normal.location(-200, 64, 10), this.normal.location(300, 70, 300),
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(negativeX);
        assertFalse(negativeX.isCancelled());
        assertEquals(101.0D, negativeX.getTo().getX());

        PlayerTeleportEvent negativeZ = new PlayerTeleportEvent(this.player.asPlayer(),
            this.normal.location(10, 64, -200), this.normal.location(300, 70, 300),
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(negativeZ);
        assertFalse(negativeZ.isCancelled());
        assertEquals(10.0D, negativeZ.getTo().getX());
        assertEquals(101.0D, negativeZ.getTo().getZ());

        PlayerTeleportEvent equalAbs = new PlayerTeleportEvent(this.player.asPlayer(),
            this.normal.location(200, 64, -200), this.normal.location(300, 70, 300),
            PlayerTeleportEvent.TeleportCause.PLUGIN);
        this.service.onPlayerTeleport(equalAbs);
        assertFalse(equalAbs.isCancelled());
        assertEquals(200.0D, equalAbs.getTo().getX());
        assertEquals(101.0D, equalAbs.getTo().getZ());
    }

    @Test
    void moveSameBlockInsideAndOutsideBoundaryBehavior() {
        Entity vehicle = mock(Entity.class);
        this.player.vehicle(vehicle);
        PlayerMoveEvent sameBlockOutside = new PlayerMoveEvent(this.player.asPlayer(),
            this.normal.location(150.1, 64, 0), this.normal.location(150.9, 64, 0));
        this.service.onPlayerMove(sameBlockOutside);
        assertFalse(sameBlockOutside.isCancelled());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(0, this.player.ejectCalls());

        PlayerMoveEvent insideMove = new PlayerMoveEvent(this.player.asPlayer(),
            this.normal.location(50, 64, 50), this.normal.location(60, 64, 60));
        this.service.onPlayerMove(insideMove);
        assertEquals(60.0D, insideMove.getTo().getX());
        assertTrue(this.player.messages().isEmpty());

        Location from = this.normal.location(99, 64, 0);
        Location to = this.normal.location(102, 64, 0);
        PlayerMoveEvent outsideMove = new PlayerMoveEvent(this.player.asPlayer(), from, to);
        this.service.onPlayerMove(outsideMove);
        assertEquals(from, outsideMove.getTo());
        assertEquals(1, this.player.ejectCalls());
        assertEquals(Collections.singletonList("P" + BorderMessage.BORDER_REACHED_BORDER),
            this.player.messages());
    }
}
