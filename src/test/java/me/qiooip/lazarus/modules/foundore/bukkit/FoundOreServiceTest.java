package me.qiooip.lazarus.modules.foundore.bukkit;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreBlocks;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreMessages;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOrePlayers;
import me.qiooip.lazarus.modules.foundore.support.FakeFoundOreSettings;
import me.qiooip.lazarus.modules.foundore.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.foundore.support.TestBukkitServer;
import me.qiooip.lazarus.modules.foundore.support.TestFoundOrePlayer;
import me.qiooip.lazarus.modules.foundore.support.TestFoundOreProfile;
import me.qiooip.lazarus.modules.foundore.support.TestFoundOreWorld;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FoundOreServiceTest {

    private ProfilesApi profiles;
    private ChatControlApi chatControl;
    private FakeFoundOreSettings settings;
    private FakeFoundOreMessages messages;
    private FakeFoundOreBlocks blocks;
    private FakeFoundOrePlayers players;
    private FakeListenerRegistrar listeners;
    private FoundOreService service;
    private Map<UUID, Userdata> userdata;
    private TestFoundOrePlayer breaker;
    private TestFoundOrePlayer receiver;
    private TestFoundOrePlayer suppressed;
    private TestFoundOrePlayer noPermission;
    private TestFoundOreProfile breakerProfile;
    private TestFoundOreProfile receiverProfile;
    private TestFoundOreProfile suppressedProfile;
    private TestFoundOreProfile noPermissionProfile;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.chatControl = mock(ChatControlApi.class);
        when(this.chatControl.isShowFoundOre()).thenReturn(true);
        this.settings = new FakeFoundOreSettings();
        this.messages = new FakeFoundOreMessages();
        this.blocks = new FakeFoundOreBlocks();
        this.players = new FakeFoundOrePlayers();
        this.listeners = new FakeListenerRegistrar();
        this.service = new FoundOreService(this.profiles, this.chatControl, this.settings, this.messages,
            this.blocks, this.players, this.listeners);
        this.breaker = new TestFoundOrePlayer("Breaker").permission("lazarus.foundore.receive");
        this.breakerProfile = this.register(this.breaker);
        this.breakerProfile.settings.setFoundOre(false);
        this.receiver = new TestFoundOrePlayer("Receiver").permission("lazarus.foundore.receive");
        this.receiverProfile = this.register(this.receiver);
        this.receiverProfile.settings.setFoundOre(true);
        this.suppressed = new TestFoundOrePlayer("Suppressed").permission("lazarus.foundore.receive");
        this.suppressedProfile = this.register(this.suppressed);
        this.suppressedProfile.settings.setFoundOre(false);
        this.noPermission = new TestFoundOrePlayer("NoPermission");
        this.noPermissionProfile = this.register(this.noPermission);
        this.noPermissionProfile.settings.setFoundOre(true);
        this.players.onlinePlayers.add(this.breaker.asPlayer());
        this.players.onlinePlayers.add(this.receiver.asPlayer());
        this.players.onlinePlayers.add(this.suppressed.asPlayer());
        this.players.onlinePlayers.add(this.noPermission.asPlayer());
    }

    private TestFoundOreProfile register(TestFoundOrePlayer target) {
        TestFoundOreProfile profile = new TestFoundOreProfile();
        this.userdata.put(target.getUniqueId(), profile.asUserdata());
        return profile;
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private BlockPlaceEvent placeEvent(Block block) {
        return new BlockPlaceEvent(block, mock(BlockState.class), block, mock(ItemStack.class),
            this.breaker.asPlayer(), true);
    }

    @Test
    void startStopRegisterUnregisterOnceAndListenerFailure() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());

        this.service.stop();
        FakeListenerRegistrar failedListeners = new FakeListenerRegistrar();
        failedListeners.failOnRegisterCall = 0;
        FoundOreService failed = new FoundOreService(this.profiles, this.chatControl, this.settings,
            this.messages, this.blocks, this.players, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void placeMarksOnlyDiamondOreWhenEnabled() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestFoundOreWorld world = new TestFoundOreWorld();
            Block ore = world.setOre(0, 0, 0);
            Block air = world.blockAt(1, 0, 0);

            this.service.onBlockPlace(this.placeEvent(ore));
            assertTrue(this.blocks.isMarked(ore));
            assertEquals(1, this.blocks.markedCalls.size());

            this.blocks.reset();
            this.service.onBlockPlace(this.placeEvent(air));
            assertTrue(this.blocks.markedCalls.isEmpty());

            this.settings.enabled = false;
            Block otherOre = world.setOre(2, 0, 0);
            this.service.onBlockPlace(this.placeEvent(otherOre));
            assertTrue(this.blocks.markedCalls.isEmpty());
        }
    }

    @Test
    void breakIgnoresDisabledCreativeChatOffNonOreAndMarkedBlocks() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestFoundOreWorld world = new TestFoundOreWorld();
            Block ore = world.setOre(0, 0, 0);

            this.settings.enabled = false;
            this.service.onBlockBreak(new BlockBreakEvent(ore, this.breaker.asPlayer()));
            assertTrue(this.blocks.unmarkedCalls.isEmpty());
            assertTrue(this.breaker.messages().isEmpty());

            this.settings.enabled = true;
            this.breaker.gameMode(GameMode.CREATIVE);
            this.service.onBlockBreak(new BlockBreakEvent(ore, this.breaker.asPlayer()));
            assertTrue(this.blocks.unmarkedCalls.isEmpty());

            this.breaker.gameMode(GameMode.SURVIVAL);
            when(this.chatControl.isShowFoundOre()).thenReturn(false);
            this.service.onBlockBreak(new BlockBreakEvent(ore, this.breaker.asPlayer()));
            assertTrue(this.blocks.unmarkedCalls.isEmpty());

            when(this.chatControl.isShowFoundOre()).thenReturn(true);
            Block stone = mock(Block.class);
            when(stone.getType()).thenReturn(Material.STONE);
            this.service.onBlockBreak(new BlockBreakEvent(stone, this.breaker.asPlayer()));
            assertTrue(this.blocks.unmarkedCalls.isEmpty());

            this.blocks.mark(ore);
            this.service.onBlockBreak(new BlockBreakEvent(ore, this.breaker.asPlayer()));
            assertTrue(this.blocks.unmarkedCalls.isEmpty());
            assertTrue(this.breaker.messages().isEmpty());
        }
    }

    @Test
    void breakClusterCountsMarksNeighborsAndBroadcastsToRecipients() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestFoundOreWorld world = new TestFoundOreWorld();
            Block origin = world.setOre(0, 0, 0);
            Block second = world.setOre(1, 0, 0);
            Block third = world.setOre(1, 0, 1);

            this.service.onBlockBreak(new BlockBreakEvent(origin, this.breaker.asPlayer()));

            assertEquals(Collections.singletonList("FOUND Breaker 3"), this.breaker.messages());
            assertEquals(Collections.singletonList("FOUND Breaker 3"), this.receiver.messages());
            assertTrue(this.suppressed.messages().isEmpty());
            assertTrue(this.noPermission.messages().isEmpty());
            assertTrue(this.blocks.unmarkedCalls.contains(origin));
            assertFalse(this.blocks.isMarked(origin));
            assertTrue(this.blocks.isMarked(second));
            assertTrue(this.blocks.isMarked(third));
        }
    }

    @Test
    void liveMessageAndMaxFiftyCount() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.messages.message = "LIVE <player> <amount>";
            this.players.onlinePlayers.clear();
            this.players.onlinePlayers.add(this.breaker.asPlayer());
            TestFoundOreWorld world = new TestFoundOreWorld();
            for(int x = 0; x <= 54; x++) {
                world.setOre(x, 0, 0);
            }

            this.service.onBlockBreak(new BlockBreakEvent(world.blockAt(0, 0, 0), this.breaker.asPlayer()));

            assertEquals(Collections.singletonList("LIVE Breaker 50"), this.breaker.messages());
            assertEquals(49, this.blocks.marked.size());
            assertFalse(this.blocks.isMarked(world.blockAt(50, 0, 0)));
        }
    }
}
