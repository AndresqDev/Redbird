package me.qiooip.lazarus.modules.reboot.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootServer;
import me.qiooip.lazarus.compat.lazarus.LegacyRebootTime;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent.KickType;
import me.qiooip.lazarus.modules.reboot.api.RebootMessage;
import me.qiooip.lazarus.modules.reboot.api.RebootTaskHandle;
import me.qiooip.lazarus.modules.reboot.support.TestBukkitServer;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRebootAdaptersTest {

    @Test
    void messagesReadLiveLanguageAndLists() {
        String oldPrefix = Language.PREFIX;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldInvalid = Language.COMMANDS_INVALID_DURATION;
        String oldNotRunning = Language.REBOOT_NOT_RUNNING;
        String oldAlready = Language.REBOOT_ALREADY_RUNNING;
        List<String> oldUsage = Language.REBOOT_USAGE;
        List<String> oldBroadcast = Language.REBOOT_BROADCAST;
        List<String> oldCanceled = Language.REBOOT_CANCELED;
        String oldKick = Language.REBOOT_PLAYER_KICK_MESSAGE;
        try {
            Language.PREFIX = "LP";
            Language.COMMANDS_NO_PERMISSION = "no-perm";
            Language.COMMANDS_INVALID_DURATION = "invalid";
            Language.REBOOT_NOT_RUNNING = "not-running";
            Language.REBOOT_ALREADY_RUNNING = "already";
            Language.REBOOT_USAGE = Arrays.asList("u1", "u2");
            Language.REBOOT_BROADCAST = Arrays.asList("b1", "b2");
            Language.REBOOT_CANCELED = Arrays.asList("c1", "c2");
            Language.REBOOT_PLAYER_KICK_MESSAGE = "kick";
            LegacyRebootMessages messages = new LegacyRebootMessages();

            assertEquals("LP", messages.prefix());
            assertEquals("no-perm", messages.message(RebootMessage.COMMANDS_NO_PERMISSION));
            assertEquals("invalid", messages.message(RebootMessage.COMMANDS_INVALID_DURATION));
            assertEquals("not-running", messages.message(RebootMessage.NOT_RUNNING));
            assertEquals("already", messages.message(RebootMessage.ALREADY_RUNNING));
            assertSame(Language.REBOOT_USAGE, messages.usage());
            assertSame(Language.REBOOT_BROADCAST, messages.broadcast());
            assertSame(Language.REBOOT_CANCELED, messages.canceled());
            assertEquals("kick", messages.kickMessage());
            Language.REBOOT_NOT_RUNNING = "changed";
            assertEquals("changed", messages.message(RebootMessage.NOT_RUNNING));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.COMMANDS_INVALID_DURATION = oldInvalid;
            Language.REBOOT_NOT_RUNNING = oldNotRunning;
            Language.REBOOT_ALREADY_RUNNING = oldAlready;
            Language.REBOOT_USAGE = oldUsage;
            Language.REBOOT_BROADCAST = oldBroadcast;
            Language.REBOOT_CANCELED = oldCanceled;
            Language.REBOOT_PLAYER_KICK_MESSAGE = oldKick;
        }
    }

    @Test
    void timeDelegatesParsingAndFormattingToLegacyStringUtils() {
        LegacyRebootTime time = new LegacyRebootTime();
        assertEquals(75, time.parseSeconds("75"));
        assertEquals(120, time.parseSeconds("2m"));
        assertEquals(0, time.parseSeconds("0"));
        assertEquals(-1, time.parseSeconds("bad"));
        assertEquals(StringUtils.formatDurationWords(75000L), time.formatDurationWords(75000L));
        assertEquals(StringUtils.formatTime(75, FormatType.SECONDS_TO_MINUTES),
            time.formatScoreboard(75));
        assertEquals("01:15", time.formatScoreboard(75));
        assertEquals("00:05", time.formatScoreboard(5));
        assertEquals("10:00", time.formatScoreboard(600));
    }

    @Test
    void schedulerUsesConfiguredPluginAsyncTimerAndBukkitSyncTasks() throws Exception {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            Runnable action = mock(Runnable.class);
            when(server.scheduler().runTaskTimerAsynchronously(plugin, action, 0L, 20L))
                .thenReturn(bukkitTask);
            LegacyRebootScheduler scheduler = new LegacyRebootScheduler(plugin);

            RebootTaskHandle handle = scheduler.scheduleAsync(0L, 20L, action);

            verify(server.scheduler()).runTaskTimerAsynchronously(plugin, action, 0L, 20L);
            handle.cancel();
            verify(bukkitTask).cancel();
        }
    }

    @Test
    void schedulerSyncDelegatesToTasksWithPluginInstance() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            field.set(null, plugin);
            LegacyRebootScheduler scheduler = new LegacyRebootScheduler(plugin);
            boolean[] ran = { false, false };

            scheduler.runSync(() -> ran[0] = true);
            scheduler.runSyncLater(() -> ran[1] = true, 20L);

            ArgumentCaptor<Runnable> syncCaptor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTask(eq(plugin), syncCaptor.capture());
            syncCaptor.getValue().run();
            assertTrue(ran[0]);
            ArgumentCaptor<Runnable> laterCaptor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTaskLater(eq(plugin), laterCaptor.capture(), eq(20L));
            laterCaptor.getValue().run();
            assertTrue(ran[1]);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void broadcastsSendThroughMessagesToConsoleAndPlayers() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            when(server.server().getConsoleSender()).thenReturn(console);
            doReturn(Arrays.asList(first, second)).when(server.server()).getOnlinePlayers();
            LegacyRebootBroadcasts broadcasts = new LegacyRebootBroadcasts();

            broadcasts.send("hello");

            verify(console).sendMessage("hello");
            verify(first).sendMessage("hello");
            verify(second).sendMessage("hello");

            broadcasts.send("");
            verify(console, org.mockito.Mockito.times(1)).sendMessage(org.mockito.ArgumentMatchers.anyString());
        }
    }

    @Test
    void serverReturnsOnlinePlayersAndKicksThroughEvent() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            doReturn(Arrays.asList(first, second)).when(server.server()).getOnlinePlayers();
            LegacyRebootServer rebootServer = new LegacyRebootServer();

            List<Player> players = rebootServer.onlinePlayers();
            assertEquals(Arrays.asList(first, second), players);

            rebootServer.kick(first, "reason");

            assertEquals(1, server.events().size());
            assertTrue(server.events().get(0) instanceof LazarusKickEvent);
            LazarusKickEvent event = (LazarusKickEvent) server.events().get(0);
            assertSame(first, event.getPlayer());
            assertEquals(KickType.REBOOT, event.getKickReason());
            assertEquals("reason", event.getKickMessage());
            verify(first).kickPlayer("reason");
        }
    }

    @Test
    void serverRespectsCancelledKickEventAndShutdownDelegates() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            doReturn(Collections.singletonList(player)).when(server.server()).getOnlinePlayers();
            doAnswer(invocation -> {
                LazarusKickEvent event = invocation.getArgument(0);
                event.setCancelled(true);
                server.events().add(event);
                return null;
            }).when(server.pluginManager()).callEvent(any(LazarusKickEvent.class));
            LegacyRebootServer rebootServer = new LegacyRebootServer();

            rebootServer.kick(player, "reason");
            rebootServer.shutdown();

            verify(player, never()).kickPlayer(org.mockito.ArgumentMatchers.anyString());
            verify(server.server()).shutdown();
            assertTrue(((LazarusKickEvent) server.events().get(0)).isCancelled());
            assertTrue(server.events().size() == 1);
        }
    }
}
