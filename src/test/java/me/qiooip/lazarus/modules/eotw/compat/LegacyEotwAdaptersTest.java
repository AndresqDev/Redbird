package me.qiooip.lazarus.modules.eotw.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwDeathbans;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwKoths;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwTime;
import me.qiooip.lazarus.compat.lazarus.LegacyEotwTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.event.FactionCreateEvent;
import me.qiooip.lazarus.factions.event.FactionCreateEvent.FactionType;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.eotw.api.EotwKoth;
import me.qiooip.lazarus.modules.eotw.support.TestBukkitServer;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.DtrRegenTimer;
import me.qiooip.lazarus.timer.scoreboard.EotwTimer;
import me.qiooip.lazarus.timer.scoreboard.PvpProtTimer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyEotwAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldClear = Config.EOTW_CLEAR_DEATHBANS_ON_START;
        double oldMinDtr = Config.FACTION_MIN_DTR;
        try {
            Config.EOTW_CLEAR_DEATHBANS_ON_START = false;
            Config.FACTION_MIN_DTR = -4.25D;
            LegacyEotwSettings settings = new LegacyEotwSettings();
            assertFalse(settings.clearDeathbansOnStart());
            assertEquals(-4.25D, settings.factionMinDtr());
            Config.EOTW_CLEAR_DEATHBANS_ON_START = true;
            assertTrue(settings.clearDeathbansOnStart());
        } finally {
            Config.EOTW_CLEAR_DEATHBANS_ON_START = oldClear;
            Config.FACTION_MIN_DTR = oldMinDtr;
        }
    }

    @Test
    void messagesReadLiveLanguageAndReplaceTimerSeconds() {
        String oldPrefix = Language.PREFIX;
        String oldKitPrefix = Language.KIT_PREFIX;
        String oldAlready = Language.EOTW_ALREADY_RUNNING;
        String oldNoKoth = Language.EOTW_NO_EOTW_KOTH;
        String oldTimer = Language.EOTW_TIMER_STARTED;
        String oldStart = Language.EOTW_BROADCAST_START;
        String oldNotRunning = Language.EOTW_NOT_RUNNING;
        String oldStop = Language.EOTW_BROADCAST_STOP;
        String oldPvp = Language.EOTW_PVP_TIMER_DISABLED;
        String oldNoPerm = Language.COMMANDS_NO_PERMISSION;
        String oldConsole = Language.COMMANDS_FOR_CONSOLE_ONLY;
        String oldInvalid = Language.COMMANDS_INVALID_DURATION;
        List<String> oldUsage = Language.EOTW_COMMAND_USAGE;
        try {
            Language.PREFIX = "LP";
            Language.KIT_PREFIX = "KP";
            Language.EOTW_ALREADY_RUNNING = "already";
            Language.EOTW_NO_EOTW_KOTH = "no-koth";
            Language.EOTW_TIMER_STARTED = "started:<seconds>:<seconds>";
            Language.EOTW_BROADCAST_START = "broadcast-start";
            Language.EOTW_NOT_RUNNING = "not-running";
            Language.EOTW_BROADCAST_STOP = "broadcast-stop";
            Language.EOTW_PVP_TIMER_DISABLED = "pvp-off";
            Language.COMMANDS_NO_PERMISSION = "no-perm";
            Language.COMMANDS_FOR_CONSOLE_ONLY = "console-only";
            Language.COMMANDS_INVALID_DURATION = "invalid-duration";
            Language.EOTW_COMMAND_USAGE = new ArrayList<>(Arrays.asList("line-1", "line-2"));
            LegacyEotwMessages messages = new LegacyEotwMessages();

            assertEquals("LP", messages.prefix());
            assertEquals("KP", messages.kitPrefix());
            assertEquals("already", messages.alreadyRunning());
            assertEquals("no-koth", messages.noEotwKoth());
            assertEquals("started:75:75", messages.timerStarted(75));
            assertEquals("started:0:0", messages.timerStarted(0));
            assertEquals("broadcast-start", messages.broadcastStart());
            assertEquals("not-running", messages.notRunning());
            assertEquals("broadcast-stop", messages.broadcastStop());
            assertEquals("pvp-off", messages.pvpTimerDisabled());
            assertEquals("no-perm", messages.noPermission());
            assertEquals("console-only", messages.consoleOnly());
            assertEquals("invalid-duration", messages.invalidDuration());
            assertSame(Language.EOTW_COMMAND_USAGE, messages.usage());
            Language.EOTW_NOT_RUNNING = "changed";
            assertEquals("changed", messages.notRunning());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.KIT_PREFIX = oldKitPrefix;
            Language.EOTW_ALREADY_RUNNING = oldAlready;
            Language.EOTW_NO_EOTW_KOTH = oldNoKoth;
            Language.EOTW_TIMER_STARTED = oldTimer;
            Language.EOTW_BROADCAST_START = oldStart;
            Language.EOTW_NOT_RUNNING = oldNotRunning;
            Language.EOTW_BROADCAST_STOP = oldStop;
            Language.EOTW_PVP_TIMER_DISABLED = oldPvp;
            Language.COMMANDS_NO_PERMISSION = oldNoPerm;
            Language.COMMANDS_FOR_CONSOLE_ONLY = oldConsole;
            Language.COMMANDS_INVALID_DURATION = oldInvalid;
            Language.EOTW_COMMAND_USAGE = oldUsage;
        }
    }

    @Test
    void timeDelegatesToLegacyStringUtils() {
        LegacyEotwTime time = new LegacyEotwTime();
        assertEquals(75, time.parseSeconds("75"));
        assertEquals(120, time.parseSeconds("2m"));
        assertEquals(0, time.parseSeconds("0"));
        assertEquals(0, time.parseSeconds("0s"));
        assertEquals(-1, time.parseSeconds("bad"));
        assertEquals(me.qiooip.lazarus.utils.StringUtils.parseSeconds("1h30m"),
            time.parseSeconds("1h30m"));
    }

    @Test
    void schedulerRunsThroughTasksSyncWithPluginInstance() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            boolean[] ran = { false };
            LegacyEotwScheduler scheduler = new LegacyEotwScheduler();

            scheduler.runSync(() -> ran[0] = true);

            ArgumentCaptor<Runnable> captor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTask(eq(plugin), captor.capture());
            captor.getValue().run();
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void playersReturnCopyOfBukkitOnlinePlayers() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            List<Player> source = new ArrayList<>(Arrays.asList(first, second));
            server.setOnlinePlayers(source);
            LegacyEotwPlayers players = new LegacyEotwPlayers();

            List<Player> online = players.onlinePlayers();

            assertEquals(Arrays.asList(first, second), online);
            source.clear();
            assertEquals(Arrays.asList(first, second), online);
        }
    }

    @Test
    void broadcastsUseConsoleAndAllPlayersAndStaffPermissionWithEmptyGuard() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            Player all = mock(Player.class);
            Player staff = mock(Player.class);
            Player normal = mock(Player.class);
            when(staff.hasPermission("lazarus.staff")).thenReturn(true);
            when(normal.hasPermission("lazarus.staff")).thenReturn(false);
            when(server.server().getConsoleSender()).thenReturn(console);
            server.setOnlinePlayers(Arrays.asList(all, staff, normal));
            LegacyEotwBroadcasts broadcasts = new LegacyEotwBroadcasts();

            broadcasts.sendMessage("");
            verify(console, never()).sendMessage(anyString());
            verify(all, never()).sendMessage(anyString());

            broadcasts.sendMessage("all-message");

            verify(console).sendMessage("all-message");
            verify(all).sendMessage("all-message");
            verify(staff).sendMessage("all-message");
            verify(normal).sendMessage("all-message");

            broadcasts.sendStaffMessage("staff-message");

            verify(console).sendMessage("staff-message");
            verify(all, times(2)).sendMessage("all-message");
            verify(staff).sendMessage("staff-message");
            verify(normal, never()).sendMessage("staff-message");
        }
    }

    @Test
    void timersDelegateToTimerManagerTimers() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            EotwTimer eotw = mock(EotwTimer.class);
            PvpProtTimer pvp = mock(PvpProtTimer.class);
            DtrRegenTimer dtr = mock(DtrRegenTimer.class);
            CommandSender sender = mock(CommandSender.class);
            Player player = mock(Player.class);
            when(manager.getEotwTimer()).thenReturn(eotw);
            when(manager.getPvpProtTimer()).thenReturn(pvp);
            when(manager.getDtrRegenTimer()).thenReturn(dtr);
            when(eotw.isActive()).thenReturn(true, false);
            when(pvp.isActive(player)).thenReturn(true, false);
            field.set(null, manager);
            LegacyEotwTimers timers = new LegacyEotwTimers();

            assertTrue(timers.isEotwTimerActive());
            assertFalse(timers.isEotwTimerActive());
            timers.activateEotwTimer(sender, 15);
            timers.cancelEotwTimer();
            assertTrue(timers.isPvpProtectionActive(player));
            assertFalse(timers.isPvpProtectionActive(player));
            timers.cancelPvpProtection(player);
            timers.cancelDtrRegen();
            timers.startDtrRegen();

            verify(eotw, times(2)).isActive();
            verify(eotw).activate(sender, 15);
            verify(eotw).cancel();
            verify(pvp, times(2)).isActive(player);
            verify(pvp).cancel(player);
            verify(dtr).cancel();
            verify(dtr).startRegenTask();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void kothsFindStartAndStopThroughKothApi() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            KothApi kothManager = mock(KothApi.class);
            KothData koth = new KothData("EOTW");
            RunningKoth running = mock(RunningKoth.class);
            when(plugin.getKothManager()).thenReturn(kothManager);
            field.set(null, plugin);
            LegacyEotwKoths adapter = new LegacyEotwKoths();

            when(kothManager.getKoth("EOTW")).thenReturn(null);
            assertNull(adapter.findKoth("EOTW"));

            when(kothManager.getKoth("EOTW")).thenReturn(koth);
            EotwKoth handle = adapter.findKoth("EOTW");
            assertNotNull(handle);
            verify(kothManager, never()).startKoth(koth);
            handle.start();
            verify(kothManager).startKoth(koth);

            when(kothManager.getRunningKoth("EOTW")).thenReturn(null);
            adapter.stopRunningKoth("EOTW");
            verify(kothManager, never()).stopKoth(running);

            when(kothManager.getRunningKoth("EOTW")).thenReturn(running);
            adapter.stopRunningKoth("EOTW");
            verify(kothManager).stopKoth(running);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void factionsDelegateRaidableSpawnStateAndPlayerFactionDtr() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            FactionsManager manager = mock(FactionsManager.class);
            SystemFaction spawn = mock(SystemFaction.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            when(manager.getFactionByName("Spawn")).thenReturn(spawn);
            when(manager.getPlayerFactionByName("Team")).thenReturn(faction);
            when(manager.getPlayerFactionByName("Ghost")).thenReturn(null);
            field.set(null, manager);
            LegacyEotwFactions adapter = new LegacyEotwFactions();

            adapter.setAllRaidable(true);
            adapter.setAllRaidable(false);
            adapter.setSpawnFactionState(false, true);
            adapter.setSpawnFactionState(true, false);
            adapter.resetPlayerFactionDtr("Team", -6.5D);
            adapter.resetPlayerFactionDtr("Ghost", -6.5D);

            verify(manager).setAllRaidable(true);
            verify(manager).setAllRaidable(false);
            verify(spawn).setSafezone(false);
            verify(spawn).setDeathban(true);
            verify(spawn).setSafezone(true);
            verify(spawn).setDeathban(false);
            verify(faction).setDtr(-6.5D);
            verify(manager).getPlayerFactionByName("Ghost");
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void deathbansAdapterClearsThroughDeathbanManagerWithoutLog() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            DeathbanApi deathbans = mock(DeathbanApi.class);
            when(plugin.getDeathbanManager()).thenReturn(deathbans);
            field.set(null, plugin);

            new LegacyEotwDeathbans().clearDeathbans();

            verify(deathbans).deleteAllDeathbans(false);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void eventsBindRegistersListenerFiltersPlayerFactionsAndUnbinds() throws Exception {
        ListenerRegistrar registrar = mock(ListenerRegistrar.class);
        LegacyEotwEvents events = new LegacyEotwEvents(registrar);
        List<String> names = new ArrayList<>();
        Method method = LegacyEotwEvents.class.getMethod("onFactionCreate",
            FactionCreateEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);
        assertNotNull(annotation);
        assertTrue(annotation.ignoreCancelled());
        assertThrows(NullPointerException.class, () -> new LegacyEotwEvents(null));
        assertThrows(NullPointerException.class, () -> events.bind(null));

        events.bind(names::add);

        verify(registrar).register(events);
        FactionCreateEvent playerCreate = mock(FactionCreateEvent.class);
        when(playerCreate.getFactionType()).thenReturn(FactionType.PLAYER_FACTION);
        when(playerCreate.getFactionName()).thenReturn("Team");
        events.onFactionCreate(playerCreate);
        assertEquals(Arrays.asList("Team"), names);

        FactionCreateEvent systemCreate = mock(FactionCreateEvent.class);
        when(systemCreate.getFactionType()).thenReturn(FactionType.SYSTEM_FACTION);
        events.onFactionCreate(systemCreate);
        assertEquals(Arrays.asList("Team"), names);

        events.unbind();
        verify(registrar).unregister(events);
        events.onFactionCreate(playerCreate);
        assertEquals(Arrays.asList("Team"), names);
    }
}
