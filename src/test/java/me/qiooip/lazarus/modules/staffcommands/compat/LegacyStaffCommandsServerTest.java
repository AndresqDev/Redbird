package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsClock;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsMemory;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsServer;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.staffcommands.support.TestStaffCommandsBukkitServer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStaffCommandsServerTest {

    @Test
    void delegatesPlayersOnlineTpsWorldsAndViewDistanceToBukkit() {
        try(TestStaffCommandsBukkitServer handle = TestStaffCommandsBukkitServer.install()) {
            Player named = mock(Player.class);
            Player uuidPlayer = mock(Player.class);
            UUID uuid = UUID.randomUUID();
            World world = mock(World.class);
            handle.playersByName.put("Admin", named);
            handle.playersByUuid.put(uuid, uuidPlayer);
            handle.tps = new double[] { 18.75, 19.5, 20.0 };
            handle.viewDistance = 7;
            handle.online.add(named);
            handle.online.add(uuidPlayer);
            handle.worlds.add(world);
            LegacyStaffCommandsServer server = new LegacyStaffCommandsServer();

            assertSame(named, server.getPlayer("Admin"));
            assertSame(uuidPlayer, server.getPlayer(uuid));
            assertEquals(Arrays.asList(named, uuidPlayer), server.onlinePlayers());
            assertEquals(18.75, server.currentTps());
            assertEquals(Collections.singletonList(world), server.worlds());
            assertEquals(7, server.viewDistance());

            handle.online.clear();
            assertTrue(server.onlinePlayers().isEmpty());
        }
    }

    @Test
    void delegatesSlotAndViewDistanceMutations() throws Exception {
        Field nmsField = NmsUtils.class.getDeclaredField("instance");
        nmsField.setAccessible(true);
        Object oldNms = nmsField.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            nmsField.set(null, nms);
            Player player = mock(Player.class);
            Player.Spigot spigot = mock(Player.Spigot.class);
            when(player.spigot()).thenReturn(spigot);
            LegacyStaffCommandsServer server = new LegacyStaffCommandsServer();

            server.changeServerSlots(42);
            server.setServerViewDistance(9);
            server.setPlayerViewDistance(player, 8);

            verify(nms).changeServerSlots(42);
            verify(nms).setViewDistance(9);
            verify(spigot).setViewDistance(8);
        } finally {
            nmsField.set(null, oldNms);
        }
    }

    @Test
    void clockReadsSystemTimeAndLiveConfigStartTime() {
        long oldStart = Config.START_TIME;
        try {
            Config.START_TIME = 12345L;
            LegacyStaffCommandsClock clock = new LegacyStaffCommandsClock();
            assertEquals(12345L, clock.startTime());
            long before = System.currentTimeMillis();
            long actual = clock.currentTimeMillis();
            long after = System.currentTimeMillis();
            assertTrue(actual >= before && actual <= after);
            Config.START_TIME = 999L;
            assertEquals(999L, clock.startTime());
        } finally {
            Config.START_TIME = oldStart;
        }
    }

    @Test
    void memoryReadsRuntimeValuesInMegabytes() {
        LegacyStaffCommandsMemory memory = new LegacyStaffCommandsMemory();
        assertEquals(Runtime.getRuntime().maxMemory() / 1024 / 1024, memory.maxMemoryMb());
        assertTrue(memory.allocatedMemoryMb() >= 0);
        assertTrue(memory.freeMemoryMb() >= 0);
        assertTrue(memory.maxMemoryMb() > 0);
    }
}
