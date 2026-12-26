package me.qiooip.lazarus.modules.staffcommands.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsReset;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyStaffCommandsUserdata;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.deathban.api.DeathbanApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.modules.staffcommands.api.StaffTask;
import me.qiooip.lazarus.modules.staffcommands.support.TestStaffCommandsBukkitServer;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyStaffCommandsDataAdaptersTest {

    @Test
    void userdataReadsHistorySetsReclaimAndDeletesThroughLivePluginManager() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ProfilesApi profiles = mock(ProfilesApi.class);
            Userdata userdata = mock(Userdata.class);
            Player player = mock(Player.class);
            List<String> deaths = Arrays.asList("d1", "d2");
            List<String> kills = Arrays.asList("k1");
            when(plugin.getUserdataManager()).thenReturn(profiles);
            when(profiles.getUserdata(player)).thenReturn(userdata);
            when(userdata.getLastDeaths()).thenReturn(deaths);
            when(userdata.getLastKills()).thenReturn(kills);
            when(userdata.isReclaimUsed()).thenReturn(true, false);
            field.set(null, plugin);
            LegacyStaffCommandsUserdata adapter = new LegacyStaffCommandsUserdata();

            assertEquals(deaths, adapter.lastDeaths(player));
            assertEquals(kills, adapter.lastKills(player));
            assertTrue(adapter.setReclaimUsed(player, true));
            assertFalse(adapter.setReclaimUsed(player, false));
            adapter.deleteAllUserdata();

            verify(userdata).setReclaimUsed(true);
            verify(userdata).setReclaimUsed(false);
            verify(profiles).deleteAllUserdata();
            verify(profiles, times(4)).getUserdata(player);

            when(profiles.getUserdata(player)).thenReturn(null);
            assertThrows(NullPointerException.class, () -> adapter.lastDeaths(player));
            assertThrows(NullPointerException.class, () -> adapter.lastKills(player));
            assertThrows(NullPointerException.class, () -> adapter.setReclaimUsed(player, true));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void resetDelegatesEveryOperationToLegacyManagers() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        Field claimField = ClaimManager.class.getDeclaredField("instance");
        Field factionsField = FactionsManager.class.getDeclaredField("instance");
        Field timerField = TimerManager.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        claimField.setAccessible(true);
        factionsField.setAccessible(true);
        timerField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);
        Object oldClaim = claimField.get(null);
        Object oldFactions = factionsField.get(null);
        Object oldTimer = timerField.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ClaimManager claims = mock(ClaimManager.class);
            FactionsManager factions = mock(FactionsManager.class);
            TimerManager timers = mock(TimerManager.class);
            DeathbanApi deathbans = mock(DeathbanApi.class);
            LeaderboardApi leaderboards = mock(LeaderboardApi.class);
            when(plugin.getDeathbanManager()).thenReturn(deathbans);
            when(plugin.getLeaderboardHandler()).thenReturn(leaderboards);
            lazarusField.set(null, plugin);
            claimField.set(null, claims);
            factionsField.set(null, factions);
            timerField.set(null, timers);
            LegacyStaffCommandsReset adapter = new LegacyStaffCommandsReset();

            adapter.log("line");
            adapter.deletePlayerFactionClaims();
            adapter.deleteAllPlayerFactions();
            adapter.resetPlayerFactionPoints();
            adapter.deleteAllDeathbans();
            adapter.deleteAllLeaderboards();
            adapter.deleteAllTimers();

            verify(plugin).log("line");
            verify(claims).deleteAllPlayerFactionClaims();
            verify(factions).deleteAllPlayerFactions();
            verify(factions).resetPlayerFactionPoints();
            verify(deathbans).deleteAllDeathbans(true);
            verify(leaderboards).deleteAllLeaderboards();
            verify(timers).deleteAllTimers();
        } finally {
            lazarusField.set(null, oldLazarus);
            claimField.set(null, oldClaim);
            factionsField.set(null, oldFactions);
            timerField.set(null, oldTimer);
        }
    }

    @Test
    void scoreboardsDelegateStaffToggle() throws Exception {
        Field field = ScoreboardManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ScoreboardManager manager = mock(ScoreboardManager.class);
            Player player = mock(Player.class);
            field.set(null, manager);
            new LegacyStaffCommandsScoreboards().toggleStaffScoreboard(player);
            verify(manager).toggleStaffScoreboard(player);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void broadcastsUseLegacyMessagesIncludingOnlinePlayersAndSkipEmpty() {
        try(TestStaffCommandsBukkitServer handle = TestStaffCommandsBukkitServer.install()) {
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            handle.online.addAll(Arrays.asList(first, second));
            LegacyStaffCommandsBroadcasts adapter = new LegacyStaffCommandsBroadcasts();

            adapter.sendMessage("hello");
            adapter.sendMessage("");

            assertEquals(Arrays.asList("hello"), handle.consoleMessages);
            verify(first).sendMessage("hello");
            verify(second).sendMessage("hello");
            verify(first, never()).sendMessage("");
            verify(second, never()).sendMessage("");
        }
    }

    @Test
    void schedulerRunsRepeatingTaskWithPluginAndCancelsReturnedHandle() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestStaffCommandsBukkitServer handle = TestStaffCommandsBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            Runnable action = () -> {
            };
            when(handle.scheduler().runTaskTimer(plugin, action, 3L, 4L)).thenReturn(bukkitTask);
            field.set(null, plugin);

            StaffTask task = new LegacyStaffCommandsScheduler().runTimer(3L, 4L, action);
            verify(handle.scheduler()).runTaskTimer(plugin, action, 3L, 4L);

            task.cancel();
            verify(bukkitTask).cancel();
        } finally {
            field.set(null, old);
        }
    }

}
