package me.qiooip.lazarus.modules.spawnteleport.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySpawnTeleportTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessage;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.TeleportTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.utils.Tasks;
import me.qiooip.lazarus.utils.StringUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySpawnTeleportAdaptersTest {

    @Test
    void settingsReadLiveConfigAndSpawnMap() {
        int oldCreditsDelay = Config.SPAWN_CREDITS_SPAWN_TELEPORT_DELAY;
        int oldKitmapDelay = Config.KITMAP_SPAWN_TELEPORT_DELAY;
        boolean oldKitmap = Config.KITMAP_MODE_ENABLED;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        try {
            Config.SPAWN_CREDITS_SPAWN_TELEPORT_DELAY = 17;
            Config.KITMAP_SPAWN_TELEPORT_DELAY = 3;
            Config.KITMAP_MODE_ENABLED = true;
            Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
            Location normal = new Location(mock(World.class), 1, 2, 3);
            Location nether = new Location(mock(World.class), 4, 5, 6);
            spawns.put(Environment.NORMAL, normal);
            spawns.put(Environment.NETHER, nether);
            Config.WORLD_SPAWNS = spawns;
            LegacySpawnTeleportSettings settings = new LegacySpawnTeleportSettings();

            assertEquals(17, settings.spawnCreditsDelay());
            assertEquals(3, settings.kitmapDelay());
            assertTrue(settings.kitmapModeEnabled());
            assertSame(normal, settings.normalSpawn());
            assertSame(normal, settings.worldSpawn(Environment.NORMAL));
            assertSame(nether, settings.worldSpawn(Environment.NETHER));
            assertEquals(null, settings.worldSpawn(Environment.THE_END));
            assertEquals(StringUtils.getWorldName(Environment.NORMAL),
                settings.worldName(Environment.NORMAL));
            assertEquals(StringUtils.getWorldName(Environment.NETHER),
                settings.worldName(Environment.NETHER));
            assertEquals(StringUtils.getWorldName(Environment.THE_END),
                settings.worldName(Environment.THE_END));

            Config.SPAWN_CREDITS_SPAWN_TELEPORT_DELAY = 1;
            assertEquals(1, settings.spawnCreditsDelay());
        } finally {
            Config.SPAWN_CREDITS_SPAWN_TELEPORT_DELAY = oldCreditsDelay;
            Config.KITMAP_SPAWN_TELEPORT_DELAY = oldKitmapDelay;
            Config.KITMAP_MODE_ENABLED = oldKitmap;
            Config.WORLD_SPAWNS = oldSpawns;
        }
    }

    @Test
    void messagesReadLiveLanguage() {
        String oldPrefix = Language.PREFIX;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldNotEnough = Language.SPAWN_CREDITS_NOT_ENOUGH_CREDITS;
        String oldCreditsTeleported = Language.SPAWN_CREDITS_TELEPORTED;
        String oldDoesntExist = Language.SPAWN_DOESNT_EXIST;
        String oldAlready = Language.SPAWN_ALREADY_TELEPORTING;
        String oldTeleported = Language.SPAWN_TELEPORTED;
        String oldStarted = Language.SPAWN_TELEPORT_STARTED;
        String oldCancelledDamage = Language.SPAWN_TELEPORT_CANCELLED_DAMAGE;
        String oldCancelledMoved = Language.SPAWN_TELEPORT_CANCELLED_MOVED;
        try {
            Language.PREFIX = "LP";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "players";
            Language.SPAWN_CREDITS_NOT_ENOUGH_CREDITS = "not-enough";
            Language.SPAWN_CREDITS_TELEPORTED = "credits-teleported";
            Language.SPAWN_DOESNT_EXIST = "missing";
            Language.SPAWN_ALREADY_TELEPORTING = "already";
            Language.SPAWN_TELEPORTED = "teleported";
            Language.SPAWN_TELEPORT_STARTED = "started";
            Language.SPAWN_TELEPORT_CANCELLED_DAMAGE = "damage";
            Language.SPAWN_TELEPORT_CANCELLED_MOVED = "moved";
            LegacySpawnTeleportMessages messages = new LegacySpawnTeleportMessages();
            assertEquals("LP", messages.prefix());
            assertEquals("players", messages.message(SpawnTeleportMessage.COMMANDS_FOR_PLAYERS_ONLY));
            assertEquals("not-enough",
                messages.message(SpawnTeleportMessage.SPAWN_CREDITS_NOT_ENOUGH_CREDITS));
            assertEquals("credits-teleported",
                messages.message(SpawnTeleportMessage.SPAWN_CREDITS_TELEPORTED));
            assertEquals("missing", messages.message(SpawnTeleportMessage.SPAWN_DOESNT_EXIST));
            assertEquals("already", messages.message(SpawnTeleportMessage.SPAWN_ALREADY_TELEPORTING));
            assertEquals("teleported", messages.message(SpawnTeleportMessage.SPAWN_TELEPORTED));
            assertEquals("started", messages.message(SpawnTeleportMessage.SPAWN_TELEPORT_STARTED));
            assertEquals("damage",
                messages.message(SpawnTeleportMessage.SPAWN_TELEPORT_CANCELLED_DAMAGE));
            assertEquals("moved", messages.message(SpawnTeleportMessage.SPAWN_TELEPORT_CANCELLED_MOVED));
            Language.SPAWN_TELEPORTED = "changed";
            assertEquals("changed", messages.message(SpawnTeleportMessage.SPAWN_TELEPORTED));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.SPAWN_CREDITS_NOT_ENOUGH_CREDITS = oldNotEnough;
            Language.SPAWN_CREDITS_TELEPORTED = oldCreditsTeleported;
            Language.SPAWN_DOESNT_EXIST = oldDoesntExist;
            Language.SPAWN_ALREADY_TELEPORTING = oldAlready;
            Language.SPAWN_TELEPORTED = oldTeleported;
            Language.SPAWN_TELEPORT_STARTED = oldStarted;
            Language.SPAWN_TELEPORT_CANCELLED_DAMAGE = oldCancelledDamage;
            Language.SPAWN_TELEPORT_CANCELLED_MOVED = oldCancelledMoved;
        }
    }

    @Test
    void timersDelegateToTeleportTimerAndAdaptRunnable() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            TeleportTimer timer = mock(TeleportTimer.class);
            Player player = mock(Player.class);
            Location location = new Location(mock(World.class), 1, 2, 3);
            when(manager.getTeleportTimer()).thenReturn(timer);
            when(timer.isActive(player)).thenReturn(true, false);
            Tasks.Callable[] captured = new Tasks.Callable[1];
            doAnswer(invocation -> {
                captured[0] = invocation.getArgument(3);
                return null;
            }).when(timer).activate(eq(player), eq(12), same(location), any(Tasks.Callable.class));
            field.set(null, manager);
            LegacySpawnTeleportTimers timers = new LegacySpawnTeleportTimers();

            assertTrue(timers.isActive(player));
            timers.activate(player, 5, location);
            boolean[] ran = { false };
            timers.activate(player, 12, location, () -> ran[0] = true);
            assertEquals(false, ran[0]);
            captured[0].call();
            assertTrue(ran[0]);
            timers.cancel(player);
            assertEquals(false, timers.isActive(player));
            verify(timer).activate(player, 5, location);
            verify(timer).activate(eq(player), eq(12), same(location), any(Tasks.Callable.class));
            verify(timer).cancel(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void profilesCaptureUserdataOncePerProfile() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            Player player = mock(Player.class);
            Userdata userdata = mock(Userdata.class);
            Userdata other = mock(Userdata.class);
            int[] credits = { 4 };
            when(lazarus.getUserdataManager()).thenReturn(profiles);
            when(profiles.getUserdata(player)).thenReturn(userdata, other);
            when(userdata.getSpawnCredits()).thenAnswer(invocation -> credits[0]);
            doAnswer(invocation -> {
                credits[0]--;
                return null;
            }).when(userdata).decrementSpawnCredits();
            when(other.getSpawnCredits()).thenReturn(9);
            field.set(null, lazarus);
            LegacySpawnTeleportProfiles adapter = new LegacySpawnTeleportProfiles();

            SpawnTeleportProfiles.Profile profile = adapter.profile(player);
            assertEquals(4, profile.spawnCredits());
            profile.decrementSpawnCredits();
            assertEquals(3, profile.spawnCredits());
            verify(userdata).decrementSpawnCredits();
            verify(profiles).getUserdata(player);

            SpawnTeleportProfiles.Profile second = adapter.profile(player);
            assertEquals(9, second.spawnCredits());
            verify(profiles, org.mockito.Mockito.times(2)).getUserdata(player);
        } finally {
            field.set(null, old);
        }
    }
}
