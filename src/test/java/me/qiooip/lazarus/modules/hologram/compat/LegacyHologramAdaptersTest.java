package me.qiooip.lazarus.modules.hologram.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramJsonCodec;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramLocationFormatter;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramPackets;
import me.qiooip.lazarus.compat.lazarus.LegacyHologramScheduler;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.hologram.api.Cancellable;
import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.bukkit.LeaderboardHologram;
import me.qiooip.lazarus.modules.hologram.bukkit.StaticHologram;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.support.TestBukkitServer;
import me.qiooip.lazarus.utils.gson.LocationTypeAdapter;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyHologramAdaptersTest {

    @Test
    void locationFormatterUsesLegacyWorldNameMappings() {
        Map<String, Object> oldValues = this.snapshotLanguage("WORLD_NAMES_OVERWORLD",
            "WORLD_NAMES_NETHER", "WORLD_NAMES_THE_END");

        try {
            Language.WORLD_NAMES_OVERWORLD = "Over";
            Language.WORLD_NAMES_NETHER = "Nether";
            Language.WORLD_NAMES_THE_END = "End";
            LegacyHologramLocationFormatter formatter = new LegacyHologramLocationFormatter();

            World normal = mock(World.class);
            World nether = mock(World.class);
            World end = mock(World.class);
            when(normal.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(nether.getEnvironment()).thenReturn(World.Environment.NETHER);
            when(end.getEnvironment()).thenReturn(World.Environment.THE_END);

            assertEquals("1, 64, -3 (Over)",
                formatter.withWorld(new Location(normal, 1.5D, 64.0D, -2.2D)));
            assertEquals("5, 70, 8 (Nether)",
                formatter.withWorld(new Location(nether, 5.9D, 70.1D, 8.5D)));
            assertEquals("-1, 0, 0 (End)",
                formatter.withWorld(new Location(end, -0.1D, 0.0D, 0.9D)));
        } finally {
            this.restoreLanguage(oldValues);
        }
    }

    @Test
    void packetsDelegateToNmsUtilsSingleton() throws Exception {
        Field instanceField = NmsUtils.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        NmsUtils nms = mock(NmsUtils.class);
        Player player = mock(Player.class);
        Location location = new Location(mock(World.class), 1.0D, 2.0D, 3.0D);

        try {
            instanceField.set(null, nms);
            LegacyHologramPackets packets = new LegacyHologramPackets();

            packets.spawn(player, 11, location, "message");
            packets.teleport(player, 12, location);
            packets.updateMessage(player, 13, "updated");
            packets.destroy(player, 14);

            verify(nms).sendHologramSpawnPacket(player, 11, location, "message");
            verify(nms).sendHologramTeleportPacket(player, 12, location);
            verify(nms).sendHologramMessagePacket(player, 13, "updated");
            verify(nms).sendHologramDestroyPacket(player, 14);
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    @Test
    void schedulerDelegatesToBukkitSchedulerWithLegacyDelays() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            BukkitScheduler bukkitScheduler = server.scheduler();
            Plugin plugin = mock(Plugin.class);
            Runnable syncRunnable = mock(Runnable.class);
            Runnable timerRunnable = mock(Runnable.class);
            Runnable asyncRunnable = mock(Runnable.class);
            BukkitTask task = mock(BukkitTask.class);
            when(Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, timerRunnable, 0L, 40L))
                .thenReturn(task);
            LegacyHologramScheduler scheduler = new LegacyHologramScheduler(plugin);

            scheduler.runSyncLater(syncRunnable, 20L);
            Cancellable cancellable = scheduler.scheduleAsyncTimer(timerRunnable, 0L, 40L);
            scheduler.runAsync(asyncRunnable);

            verify(bukkitScheduler).runTaskLater(plugin, syncRunnable, 20L);
            verify(bukkitScheduler).runTaskTimerAsynchronously(plugin, timerRunnable, 0L, 40L);
            verify(bukkitScheduler).runTaskAsynchronously(plugin, asyncRunnable);
            cancellable.cancel();
            verify(task).cancel();
        }
    }

    @Test
    void jsonCodecDelegatesToPluginGsonPreservesFormatAndLegacyDeserializationFailure() throws Exception {
        Field instanceField = Lazarus.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        Object oldInstance = instanceField.get(null);
        Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls()
            .enableComplexMapKeySerialization()
            .excludeFieldsWithModifiers(Modifier.TRANSIENT, Modifier.STATIC)
            .registerTypeAdapter(Location.class, new LocationTypeAdapter())
            .create();
        Lazarus plugin = mock(Lazarus.class);
        when(plugin.getGson()).thenReturn(gson);
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        FakeHologramLeaderboards leaderboards = new FakeHologramLeaderboards();
        StaticHologram staticHologram = new StaticHologram(3, new Location(world, 1.5D, 70.5D, -2.25D));
        LeaderboardHologram leaderboardHologram = new LeaderboardHologram(4,
            new Location(world, 3.0D, 80.0D, 4.0D), LeaderboardKind.PLAYER_KILLS, leaderboards);
        String expectedJson = "[\n"
            + "  {\n"
            + "    \"lines\": [\n"
            + "      \"Hologram 3 (edit me)\"\n"
            + "    ],\n"
            + "    \"id\": 3,\n"
            + "    \"location\": \"world|1.5|70.5|-2.25|0.0|0.0\"\n"
            + "  },\n"
            + "  {\n"
            + "    \"leaderboardType\": \"PLAYER_KILLS\",\n"
            + "    \"id\": 4,\n"
            + "    \"location\": \"world|3.0|80.0|4.0|0.0|0.0\"\n"
            + "  }\n"
            + "]";

        try {
            instanceField.set(null, plugin);
            LegacyHologramJsonCodec codec = new LegacyHologramJsonCodec();
            List<Hologram> holograms = new ArrayList<>(Arrays.asList(staticHologram, leaderboardHologram));

            assertEquals(expectedJson, codec.serialize(holograms));
            assertEquals("[]", codec.serialize(Collections.emptyList()));
            List<Hologram> empty = codec.deserialize("[]");
            assertEquals(Collections.emptyList(), empty);
            assertNull(codec.deserialize("null"));
            assertThrows(RuntimeException.class, () -> codec.deserialize("[{\"id\":1}]"));
            verify(plugin, times(5)).getGson();
        } finally {
            instanceField.set(null, oldInstance);
        }
    }

    private Map<String, Object> snapshotLanguage(String... names) {
        Map<String, Object> values = new HashMap<>();
        for(String name : names) {
            try {
                values.put(name, Language.class.getField(name).get(null));
            } catch(ReflectiveOperationException error) {
                throw new IllegalStateException(error);
            }
        }
        return values;
    }

    private void restoreLanguage(Map<String, Object> values) {
        for(Map.Entry<String, Object> entry : values.entrySet()) {
            try {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            } catch(ReflectiveOperationException error) {
                throw new IllegalStateException(error);
            }
        }
    }
}
