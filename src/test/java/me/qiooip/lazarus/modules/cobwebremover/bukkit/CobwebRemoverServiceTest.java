package me.qiooip.lazarus.modules.cobwebremover.bukkit;

import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverClock;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeCobwebRemoverSettings;
import me.qiooip.lazarus.modules.cobwebremover.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.cobwebremover.support.TestBukkitServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CobwebRemoverServiceTest {

    private FakeCobwebRemoverSettings settings;
    private FakeCobwebRemoverClock clock;
    private FakeCobwebRemoverScheduler scheduler;
    private FakeListenerRegistrar listeners;
    private CobwebRemoverService service;
    private TestBukkitServer bukkit;
    private Player player;
    private Map<Block, Integer> airAssignments;

    @BeforeEach
    void setUp() {
        this.settings = new FakeCobwebRemoverSettings();
        this.clock = new FakeCobwebRemoverClock();
        this.scheduler = new FakeCobwebRemoverScheduler();
        this.listeners = new FakeListenerRegistrar();
        this.service = new CobwebRemoverService(this.settings, this.clock, this.scheduler, this.listeners);
        this.bukkit = TestBukkitServer.install();
        this.player = mock(Player.class);
        this.airAssignments = new HashMap<>();
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
        this.bukkit.close();
    }

    private Block block(Material material) {
        Block block = mock(Block.class);
        Location location = mock(Location.class);
        when(block.getType()).thenReturn(material);
        when(block.getLocation()).thenReturn(location);
        when(location.getBlock()).thenReturn(block);
        doAnswer(invocation -> {
            if(invocation.getArgument(0) == Material.AIR) {
                this.airAssignments.merge(block, 1, Integer::sum);
            }
            return null;
        }).when(block).setType(any(Material.class));
        return block;
    }

    private BlockPlaceEvent place(Block block) {
        return new BlockPlaceEvent(block, mock(BlockState.class), block, mock(ItemStack.class),
            this.player, true);
    }

    private BlockBreakEvent breakEvent(Block block) {
        return new BlockBreakEvent(block, this.player);
    }

    private int totalAirAssignments() {
        return this.airAssignments.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Test
    void startStopRegisterUnregisterScheduleAndCancelOnce() {
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertEquals(1, this.scheduler.asyncCalls);
        assertEquals(0L, this.scheduler.asyncDelay);
        assertEquals(20L, this.scheduler.asyncPeriod);
        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertEquals(1, this.scheduler.task.cancelCalls);
        this.service.stop();
        assertEquals(1, this.scheduler.task.cancelCalls);
        assertEquals(1, this.scheduler.asyncCalls);
    }

    @Test
    void stopBeforeStartDoesNothing() {
        this.service.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(0, this.scheduler.asyncCalls);
        assertEquals(0, this.scheduler.task.cancelCalls);
    }

    @Test
    void disabledAtStartupDoesNotRegisterOrSchedule() {
        this.settings.enabled = false;
        Block web = this.block(Material.WEB);

        this.service.start();
        this.service.onBlockPlace(this.place(web));

        assertTrue(this.listeners.registered.isEmpty());
        assertEquals(0, this.scheduler.asyncCalls);
        this.clock.now = 100000L;
        assertEquals(0, this.totalAirAssignments());
        this.service.stop();
        assertEquals(0, this.scheduler.task.cancelCalls);
    }

    @Test
    void listenerFailureDoesNotScheduleTask() {
        this.listeners.failOnRegisterCall = 0;
        try {
            this.service.start();
        } catch(IllegalStateException ignored) {
        }
        assertEquals(0, this.scheduler.asyncCalls);
        this.service.stop();
        assertEquals(0, this.scheduler.task.cancelCalls);
    }

    @Test
    void placedWebExpiresUsingClockAndRemoveAfterAndRunsSync() {
        this.settings.removeAfterSeconds = 30;
        this.clock.now = 5000L;
        this.service.start();
        Block web = this.block(Material.WEB);

        this.service.onBlockPlace(this.place(web));
        this.clock.now = 34999L;
        this.scheduler.tick();
        this.scheduler.runSync();
        assertEquals(0, this.totalAirAssignments());

        this.clock.now = 35000L;
        this.scheduler.tick();
        assertEquals(0, this.totalAirAssignments());
        this.scheduler.runSync();
        assertEquals(1, this.totalAirAssignments());
        assertEquals(1, this.airAssignments.get(web));
    }

    @Test
    void nonWebAndDisabledLiveAreNotScheduled() {
        this.service.start();
        Block stone = this.block(Material.STONE);
        Block web = this.block(Material.WEB);
        this.service.onBlockPlace(this.place(stone));
        this.settings.enabled = false;
        this.service.onBlockPlace(this.place(web));
        this.clock.now = 100000000L;
        this.scheduler.tick();
        this.scheduler.runSync();

        assertEquals(0, this.totalAirAssignments());
    }

    @Test
    void breakingWebBeforeExpiryCancelsRemoval() {
        this.settings.removeAfterSeconds = 1;
        this.clock.now = 1000L;
        this.service.start();
        Block web = this.block(Material.WEB);
        this.service.onBlockPlace(this.place(web));

        this.service.onBlockBreak(this.breakEvent(web));
        this.clock.now = 10000L;
        this.scheduler.tick();
        this.scheduler.runSync();

        assertEquals(0, this.totalAirAssignments());
    }

    @Test
    void breakingNonWebOrDisabledLiveIsIgnored() {
        this.settings.removeAfterSeconds = 1;
        this.clock.now = 1000L;
        this.service.start();
        Block web = this.block(Material.WEB);
        this.service.onBlockPlace(this.place(web));
        this.settings.enabled = false;

        this.service.onBlockBreak(this.breakEvent(web));
        this.settings.enabled = true;
        this.clock.now = 10000L;
        this.scheduler.tick();
        this.scheduler.runSync();

        assertEquals(1, this.totalAirAssignments());
    }

    @Test
    void tickRemovesAtMostFiftyExpiredBlocks() {
        this.settings.removeAfterSeconds = 1;
        this.clock.now = 0L;
        this.service.start();
        List<Block> webs = new ArrayList<>();
        for(int i = 0; i < 55; i++) {
            Block web = this.block(Material.WEB);
            webs.add(web);
            this.service.onBlockPlace(this.place(web));
        }
        this.clock.now = 10000L;

        this.scheduler.tick();
        this.scheduler.runSync();
        assertEquals(50, this.totalAirAssignments());

        this.scheduler.tick();
        this.scheduler.runSync();
        assertEquals(55, this.totalAirAssignments());
        for(Block web : webs) {
            assertEquals(1, this.airAssignments.get(web));
        }
    }

    @Test
    void stopClearsPendingBlocksAndCancelsTask() {
        this.settings.removeAfterSeconds = 30;
        this.clock.now = 0L;
        this.service.start();
        Block first = this.block(Material.WEB);
        Block second = this.block(Material.WEB);
        this.service.onBlockPlace(this.place(first));
        this.service.onBlockPlace(this.place(second));

        this.service.stop();

        assertEquals(2, this.totalAirAssignments());
        assertEquals(1, this.airAssignments.get(first));
        assertEquals(1, this.airAssignments.get(second));
        assertEquals(1, this.scheduler.task.cancelCalls);
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void emptyTickStillSchedulesSyncTask() {
        this.service.start();
        this.scheduler.tick();
        assertEquals(1, this.scheduler.syncTasks.size());
        this.scheduler.runSync();
        assertEquals(0, this.totalAirAssignments());
    }

    @Test
    void eventHandlerAnnotationsMatchLegacy() throws Exception {
        Method place = CobwebRemoverService.class.getMethod("onBlockPlace", BlockPlaceEvent.class);
        Method breakMethod = CobwebRemoverService.class.getMethod("onBlockBreak", BlockBreakEvent.class);

        assertEquals(true, place.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(true, breakMethod.getAnnotation(EventHandler.class).ignoreCancelled());
        assertEquals(EventPriority.NORMAL, place.getAnnotation(EventHandler.class).priority());
        assertEquals(EventPriority.NORMAL, breakMethod.getAnnotation(EventHandler.class).priority());
    }
}
