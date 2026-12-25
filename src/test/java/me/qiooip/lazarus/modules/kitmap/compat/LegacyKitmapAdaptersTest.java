package me.qiooip.lazarus.modules.kitmap.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapCommands;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyKitmapWorlds;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTaskHandle;
import me.qiooip.lazarus.modules.kitmap.support.TestBukkitServer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import me.qiooip.lazarus.timer.scoreboard.TeleportTimer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyKitmapAdaptersTest {

    @Test
    void settingsReadLiveConfigAndSpawnMap() {
        boolean oldMode = Config.KITMAP_MODE_ENABLED;
        boolean oldClear = Config.KITMAP_CLEAR_ITEMS_ENABLED;
        int oldInterval = Config.KITMAP_CLEAR_ITEMS_INTERVAL;
        boolean oldDrop = Config.KITMAP_DISABLE_ITEM_DROP_IN_SAFEZONE;
        boolean oldReward = Config.KITMAP_KILL_REWARD_ENABLED;
        List<String> oldCommands = Config.KITMAP_KILL_REWARD;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        try {
            Config.KITMAP_MODE_ENABLED = true;
            Config.KITMAP_CLEAR_ITEMS_ENABLED = true;
            Config.KITMAP_CLEAR_ITEMS_INTERVAL = 12;
            Config.KITMAP_DISABLE_ITEM_DROP_IN_SAFEZONE = false;
            Config.KITMAP_KILL_REWARD_ENABLED = true;
            Config.KITMAP_KILL_REWARD = Arrays.asList("give <player> 1");
            Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
            Location normal = new Location(mock(World.class), 1, 2, 3);
            spawns.put(Environment.NORMAL, normal);
            Config.WORLD_SPAWNS = spawns;
            LegacyKitmapSettings settings = new LegacyKitmapSettings();

            assertTrue(settings.kitmapModeEnabled());
            assertTrue(settings.clearItemsEnabled());
            assertEquals(12, settings.clearItemsInterval());
            assertFalse(settings.disableItemDropInSafezone());
            assertTrue(settings.killRewardEnabled());
            assertEquals(Arrays.asList("give <player> 1"), settings.killRewardCommands());
            assertSame(normal, settings.normalSpawn());
            Config.KITMAP_MODE_ENABLED = false;
            assertFalse(settings.kitmapModeEnabled());
        } finally {
            Config.KITMAP_MODE_ENABLED = oldMode;
            Config.KITMAP_CLEAR_ITEMS_ENABLED = oldClear;
            Config.KITMAP_CLEAR_ITEMS_INTERVAL = oldInterval;
            Config.KITMAP_DISABLE_ITEM_DROP_IN_SAFEZONE = oldDrop;
            Config.KITMAP_KILL_REWARD_ENABLED = oldReward;
            Config.KITMAP_KILL_REWARD = oldCommands;
            Config.WORLD_SPAWNS = oldSpawns;
        }
    }

    @Test
    void messagesReadLiveLanguage() {
        String oldPrefix = Language.FACTION_PREFIX;
        String oldMessage = Language.KITMAP_DENY_ITEM_DROP;
        try {
            Language.FACTION_PREFIX = "FP";
            Language.KITMAP_DENY_ITEM_DROP = "deny";
            LegacyKitmapMessages messages = new LegacyKitmapMessages();
            assertEquals("FPdeny", messages.denyDropMessage());
            Language.KITMAP_DENY_ITEM_DROP = "changed";
            assertEquals("FPchanged", messages.denyDropMessage());
        } finally {
            Language.FACTION_PREFIX = oldPrefix;
            Language.KITMAP_DENY_ITEM_DROP = oldMessage;
        }
    }

    @Test
    void timersDelegateToTimerManager() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            TeleportTimer teleport = mock(TeleportTimer.class);
            Player player = mock(Player.class);
            when(manager.getPvpProtTimer()).thenReturn(pvp);
            when(manager.getTeleportTimer()).thenReturn(teleport);
            field.set(null, manager);
            LegacyKitmapTimers timers = new LegacyKitmapTimers();

            timers.clearPvpProtections();
            timers.cancelTeleport(player);

            verify(pvp).clearPvpProtections();
            verify(teleport).cancel(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void claimsDelegateSafezoneCheckToClaimManager() throws Exception {
        Field field = ClaimManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ClaimManager manager = mock(ClaimManager.class);
            Faction faction = mock(Faction.class);
            Player player = mock(Player.class);
            when(manager.getFactionAt(player)).thenReturn(faction);
            when(faction.isSafezone()).thenReturn(true, false);
            field.set(null, manager);
            LegacyKitmapClaims claims = new LegacyKitmapClaims();

            assertTrue(claims.isSafezone(player));
            assertFalse(claims.isSafezone(player));
            verify(manager, org.mockito.Mockito.times(2)).getFactionAt(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void commandsDispatchThroughBukkitConsoleSender() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            when(server.server().getConsoleSender()).thenReturn(console);
            LegacyKitmapCommands commands = new LegacyKitmapCommands();

            commands.dispatchConsole("give P 1");

            verify(server.server()).dispatchCommand(console, "give P 1");
        }
    }

    @Test
    void schedulerSchedulesSyncTimerAndAsyncThroughTasks() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            BukkitTask task = mock(BukkitTask.class);
            Runnable action = mock(Runnable.class);
            when(server.scheduler().runTaskTimer(plugin, action, 0L, 600L)).thenReturn(task);
            LegacyKitmapScheduler scheduler = new LegacyKitmapScheduler(plugin);

            KitmapTaskHandle handle = scheduler.runSyncTimer(0L, 600L, action);
            verify(server.scheduler()).runTaskTimer(plugin, action, 0L, 600L);
            handle.cancel();
            verify(task).cancel();

            boolean[] ran = { false };
            scheduler.runAsync(() -> ran[0] = true);
            ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTaskAsynchronously(eq(plugin), captor.capture());
            captor.getValue().run();
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void worldsDelegateToBukkitWorlds() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            World first = mock(World.class);
            World second = mock(World.class);
            when(server.server().getWorlds()).thenReturn(Arrays.asList(first, second));
            LegacyKitmapWorlds worlds = new LegacyKitmapWorlds();
            assertEquals(Arrays.asList(first, second), worlds.worlds());
        }
    }
}
