package me.qiooip.lazarus.modules.netherportaltrap.bukkit;

import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessage;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeNetherPortalTrapMessages;
import me.qiooip.lazarus.modules.netherportaltrap.support.FakeNetherPortalTrapScheduler;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NetherPortalTrapServiceTest {

    private FakeNetherPortalTrapMessages messages;
    private FakeNetherPortalTrapScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private NetherPortalTrapService service;
    private Player player;
    private List<String> playerMessages;
    private List<BlockChange> blockChanges;
    private Map<String, Material> types;
    private Map<String, Block> blocks;
    private Map<String, Location> locations;

    @BeforeEach
    void setUp() {
        this.messages = new FakeNetherPortalTrapMessages();
        this.scheduler = new FakeNetherPortalTrapScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.service = new NetherPortalTrapService(this.messages, this.scheduler, this.listeners);
        this.player = mock(Player.class);
        this.playerMessages = new ArrayList<>();
        this.blockChanges = new ArrayList<>();
        this.types = new HashMap<>();
        this.blocks = new HashMap<>();
        this.locations = new HashMap<>();

        doAnswer(invocation -> {
            this.playerMessages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
        doAnswer(invocation -> {
            this.blockChanges.add(new BlockChange(invocation.getArgument(0),
                invocation.getArgument(1), invocation.getArgument(2)));
            return null;
        }).when(this.player).sendBlockChange(org.mockito.ArgumentMatchers.any(Location.class),
            org.mockito.ArgumentMatchers.any(Material.class), org.mockito.ArgumentMatchers.anyByte());
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private Block block(int x, int y, int z) {
        String key = x + "," + y + "," + z;
        Block existing = this.blocks.get(key);
        if(existing != null) return existing;

        Block block = mock(Block.class);
        Location location = mock(Location.class);
        this.blocks.put(key, block);
        this.locations.put(key, location);
        when(block.getType()).thenAnswer(invocation -> this.types.getOrDefault(key, Material.AIR));
        when(block.getLocation()).thenReturn(location);
        when(block.getRelative(anyInt(), anyInt(), anyInt())).thenAnswer(invocation -> {
            int dx = invocation.getArgument(0);
            int dy = invocation.getArgument(1);
            int dz = invocation.getArgument(2);
            return this.block(x + dx, y + dy, z + dz);
        });
        return block;
    }

    private void setBlock(int x, int y, int z, Material material) {
        this.types.put(x + "," + y + "," + z, material);
    }

    private void playerAt(int feetX, int feetY, int feetZ, int eyeY) {
        Location feet = mock(Location.class);
        Block feetBlock = this.block(feetX, feetY, feetZ);
        when(feet.getBlock()).thenReturn(feetBlock);
        Location eye = mock(Location.class);
        Block eyeBlock = this.block(feetX, eyeY, feetZ);
        when(eye.getBlock()).thenReturn(eyeBlock);
        when(this.player.getLocation()).thenReturn(feet);
        when(this.player.getEyeLocation()).thenReturn(eye);
    }

    private PlayerInteractEvent interact(Action action, Block clicked) {
        return new PlayerInteractEvent(this.player, action, null, clicked, BlockFace.UP);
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
        NetherPortalTrapService failed = new NetherPortalTrapService(this.messages,
            this.scheduler, failedListeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(failedListeners.registered.isEmpty());
        assertTrue(failedListeners.unregistered.isEmpty());
    }

    @Test
    void portalInteractSchedulesBlockChangesInLoopOrderAndSendsMessageOnce() {
        this.setBlock(0, 0, 0, Material.PORTAL);
        this.setBlock(0, 1, 0, Material.PORTAL);
        this.setBlock(-1, 0, 0, Material.PORTAL);
        this.setBlock(0, 0, 1, Material.STONE);
        this.playerAt(0, 0, 0, 1);
        Block clicked = this.block(0, 0, 0);
        PlayerInteractEvent event = this.interact(Action.RIGHT_CLICK_BLOCK, clicked);

        this.service.onPlayerInteract(event);

        assertFalse(event.isCancelled());
        assertEquals(3, this.scheduler.tasks.size());
        assertTrue(this.blockChanges.isEmpty());
        assertEquals(Collections.singletonList("P" + NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX),
            this.playerMessages);

        this.scheduler.runAll();

        assertEquals(3, this.blockChanges.size());
        assertSame(this.locations.get("-1,0,0"), this.blockChanges.get(0).location);
        assertSame(this.locations.get("0,0,0"), this.blockChanges.get(1).location);
        assertSame(this.locations.get("0,1,0"), this.blockChanges.get(2).location);
        for(BlockChange change : this.blockChanges) {
            assertEquals(Material.AIR, change.material);
            assertEquals((byte) 0, change.data);
        }
    }

    @Test
    void notInPortalIgnoredWhenFeetOrEyeBlockIsNotPortal() {
        this.setBlock(0, 0, 0, Material.PORTAL);
        this.setBlock(0, 1, 0, Material.AIR);
        this.playerAt(0, 0, 0, 1);
        Block clicked = this.block(0, 0, 0);

        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_BLOCK, clicked));

        assertTrue(this.scheduler.tasks.isEmpty());
        assertTrue(this.playerMessages.isEmpty());

        this.setBlock(0, 0, 0, Material.AIR);
        this.setBlock(0, 1, 0, Material.PORTAL);
        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_BLOCK, clicked));
        assertTrue(this.scheduler.tasks.isEmpty());
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void nonRightClickActionIgnoredEvenInPortal() {
        this.setBlock(0, 0, 0, Material.PORTAL);
        this.setBlock(0, 1, 0, Material.PORTAL);
        this.playerAt(0, 0, 0, 1);
        Block clicked = this.block(0, 0, 0);

        this.service.onPlayerInteract(this.interact(Action.LEFT_CLICK_BLOCK, clicked));
        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_AIR, null));

        assertTrue(this.scheduler.tasks.isEmpty());
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void nonPortalClickedBlockIgnoredEvenInPortal() {
        this.setBlock(0, 0, 0, Material.PORTAL);
        this.setBlock(0, 1, 0, Material.PORTAL);
        this.setBlock(1, 0, 0, Material.STONE);
        this.playerAt(0, 0, 0, 1);

        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_BLOCK, this.block(1, 0, 0)));

        assertTrue(this.scheduler.tasks.isEmpty());
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void messagesAreReadLiveOnEachInteraction() {
        this.setBlock(0, 0, 0, Material.PORTAL);
        this.setBlock(0, 1, 0, Material.PORTAL);
        this.playerAt(0, 0, 0, 1);
        Block clicked = this.block(0, 0, 0);

        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_BLOCK, clicked));
        assertEquals(Collections.singletonList("P" + NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX),
            this.playerMessages);
        this.scheduler.runAll();
        this.blockChanges.clear();
        this.playerMessages.clear();
        this.messages.prefix = "L:";
        this.messages.put(NetherPortalTrapMessage.NETHER_PORTAL_TRAP_FIX, "Portal fix");

        this.service.onPlayerInteract(this.interact(Action.RIGHT_CLICK_BLOCK, clicked));
        assertEquals(Collections.singletonList("L:Portal fix"), this.playerMessages);
        assertEquals(2, this.scheduler.tasks.size());
        this.scheduler.runAll();
        assertEquals(2, this.blockChanges.size());
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = NetherPortalTrapService.class.getMethod("onPlayerInteract", PlayerInteractEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertEquals(true, annotation.ignoreCancelled());
        assertEquals(EventPriority.NORMAL, annotation.priority());
    }

    private static final class BlockChange {

        private final Location location;
        private final Material material;
        private final byte data;

        private BlockChange(Location location, Material material, byte data) {
            this.location = location;
            this.material = material;
            this.data = data;
        }
    }
}
