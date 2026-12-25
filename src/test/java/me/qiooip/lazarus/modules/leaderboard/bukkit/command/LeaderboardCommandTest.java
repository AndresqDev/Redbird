package me.qiooip.lazarus.modules.leaderboard.bukkit.command;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardApi;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.support.FakeLeaderboardSettings;
import me.qiooip.lazarus.modules.leaderboard.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class LeaderboardCommandTest {

    private LeaderboardApi api;
    private FakeLeaderboardMessages messages;
    private FakeLeaderboardSettings settings;
    private LeaderboardCommandHandler leaderboard;
    private TopBalanceCommandHandler topBalance;
    private TopDeathsCommandHandler topDeaths;
    private TopKillsCommandHandler topKills;
    private TopKillstreakCommandHandler topKillstreak;

    @BeforeEach
    void setUp() {
        this.api = mock(LeaderboardApi.class);
        this.messages = new FakeLeaderboardMessages();
        this.settings = new FakeLeaderboardSettings();
        this.leaderboard = new LeaderboardCommandHandler(this.api, this.messages, this.settings);
        this.topBalance = new TopBalanceCommandHandler(this.api, this.messages);
        this.topDeaths = new TopDeathsCommandHandler(this.api, this.messages);
        this.topKills = new TopKillsCommandHandler(this.api, this.messages);
        this.topKillstreak = new TopKillstreakCommandHandler(this.api, this.messages, this.settings);
    }

    @Test
    void leaderboardPermissionDeniedUsesLiveMessages() {
        TestConsoleSender sender = new TestConsoleSender();
        this.messages.prefix = "LIVE";
        this.messages.put(LeaderboardMessage.COMMANDS_NO_PERMISSION, "DENIED");

        assertTrue(this.leaderboard.execute(sender, "leaderboard", new String[]{"kills"}));

        assertEquals(Collections.singletonList("LIVEDENIED"), sender.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void leaderboardValidatesUsageTypeAndKitmapMode() {
        TestConsoleSender sender = new TestConsoleSender("lazarus.leaderboard");
        this.messages.prefix = "LIVE";

        this.leaderboard.execute(sender, "leaderboard", new String[0]);
        assertEquals(Collections.singletonList("LIVEUSAGE"), sender.getMessages());

        sender.clearMessages();
        this.leaderboard.execute(sender, "lb", new String[]{"unknown", "extra"});
        assertEquals(Collections.singletonList("LIVETYPE_MISSING unknown"), sender.getMessages());

        sender.clearMessages();
        this.settings.kitmapModeEnabled = false;
        this.leaderboard.execute(sender, "leaderboard", new String[]{"killstreak"});
        assertEquals(Collections.singletonList("LIVEKITMAP_ONLY"), sender.getMessages());

        sender.clearMessages();
        this.settings.kitmapModeEnabled = true;
        this.leaderboard.execute(sender, "leaderboard", new String[]{"kills"});
        this.leaderboard.execute(sender, "leaderboard", new String[]{"DEATHS", "ignored"});
        this.leaderboard.execute(sender, "leaderboard", new String[]{"Balance"});
        this.leaderboard.execute(sender, "bit", new String[]{"killstreak"});
        assertEquals(Collections.emptyList(), sender.getMessages());
        verify(this.api).sendPlayerLeaderboard(sender, PlayerBoardType.KILLS);
        verify(this.api).sendPlayerLeaderboard(sender, PlayerBoardType.DEATHS);
        verify(this.api).sendPlayerLeaderboard(sender, PlayerBoardType.BALANCE);
        verify(this.api).sendPlayerLeaderboard(sender, PlayerBoardType.KILLSTREAK);
    }

    @Test
    void leaderboardTabulatesOnlyWithOneArgumentPermissionAndEmptyInput() {
        TestConsoleSender denied = new TestConsoleSender();
        TestConsoleSender allowed = new TestConsoleSender("lazarus.leaderboard");

        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(allowed, "leaderboard", new String[0]));
        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(denied, "leaderboard", new String[]{""}));
        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(denied, "leaderboard", new String[0]));

        assertEquals(Arrays.asList("kills", "deaths", "balance", "killstreak"),
            this.leaderboard.tabComplete(allowed, "leaderboard", new String[]{""}));
        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(allowed, "leaderboard", new String[]{"k"}));
        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(allowed, "leaderboard", new String[]{"KILLS"}));
        assertEquals(Collections.emptyList(),
            this.leaderboard.tabComplete(allowed, "leaderboard", new String[]{" "}));
    }

    @Test
    void topCommandsCheckPermissionsBeforeDelegating() {
        TestConsoleSender denied = new TestConsoleSender();
        this.messages.prefix = "LIVE";

        assertTrue(this.topBalance.execute(denied, "topbalance", new String[0]));
        assertTrue(this.topDeaths.execute(denied, "topdeaths", new String[0]));
        assertTrue(this.topKills.execute(denied, "topkills", new String[0]));
        assertTrue(this.topKillstreak.execute(denied, "topkillstreak", new String[0]));
        assertEquals(Arrays.asList("LIVENO_PERMISSION", "LIVENO_PERMISSION", "LIVENO_PERMISSION",
            "LIVENO_PERMISSION"), denied.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void topCommandsDelegateCorrectTypesAndIgnoreArguments() {
        TestConsoleSender balance = new TestConsoleSender("lazarus.topbalance");
        TestConsoleSender deaths = new TestConsoleSender("lazarus.topdeaths");
        TestConsoleSender kills = new TestConsoleSender("lazarus.topkills");
        TestConsoleSender streak = new TestConsoleSender("lazarus.topkillstreak");
        this.settings.kitmapModeEnabled = true;

        assertTrue(this.topBalance.execute(balance, "topbalance", new String[]{"ignored"}));
        assertTrue(this.topDeaths.execute(deaths, "topdeaths", new String[0]));
        assertTrue(this.topKills.execute(kills, "topkills", new String[]{"ignored"}));
        assertTrue(this.topKillstreak.execute(streak, "topkillstreak", new String[]{"ignored"}));

        verify(this.api).sendPlayerLeaderboard(balance, PlayerBoardType.BALANCE);
        verify(this.api).sendPlayerLeaderboard(deaths, PlayerBoardType.DEATHS);
        verify(this.api).sendPlayerLeaderboard(kills, PlayerBoardType.KILLS);
        verify(this.api).sendPlayerLeaderboard(streak, PlayerBoardType.KILLSTREAK);
        assertTrue(balance.getMessages().isEmpty());
        assertTrue(deaths.getMessages().isEmpty());
        assertTrue(kills.getMessages().isEmpty());
        assertTrue(streak.getMessages().isEmpty());
    }

    @Test
    void topKillstreakRejectsNonKitmapAfterPermissionCheck() {
        TestConsoleSender denied = new TestConsoleSender();
        TestConsoleSender allowed = new TestConsoleSender("lazarus.topkillstreak");
        this.settings.kitmapModeEnabled = false;

        this.topKillstreak.execute(denied, "topkillstreak", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.getMessages());
        verify(this.api, never()).sendPlayerLeaderboard(denied, PlayerBoardType.KILLSTREAK);

        this.topKillstreak.execute(allowed, "topkillstreak", new String[0]);
        assertEquals(Collections.singletonList("PKITMAP_ONLY"), allowed.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void topCommandsCompleteDefaultPlayersOnlyWhenPermitted() {
        TestConsoleSender denied = new TestConsoleSender();
        TestConsoleSender balance = new TestConsoleSender("lazarus.topbalance");
        TestConsoleSender deaths = new TestConsoleSender("lazarus.topdeaths");
        TestConsoleSender kills = new TestConsoleSender("lazarus.topkills");
        TestConsoleSender streak = new TestConsoleSender("lazarus.topkillstreak");

        for(me.qiooip.lazarus.platform.bukkit.commands.CommandHandler handler : Arrays.asList(
            this.topBalance, this.topDeaths, this.topKills, this.topKillstreak)) {
            assertEquals(Collections.emptyList(), handler.tabComplete(denied, "any", new String[]{""}));
            assertEquals(Collections.emptyList(), handler.tabComplete(denied, "any", new String[0]));
        }
        for(me.qiooip.lazarus.platform.bukkit.commands.CommandHandler handler : Arrays.asList(
            this.topBalance, this.topDeaths, this.topKills, this.topKillstreak)) {
            assertEquals(Collections.emptyList(), handler.tabComplete(balance, "any", new String[0]));
            assertEquals(Collections.emptyList(), handler.tabComplete(deaths, "any", new String[0]));
            assertEquals(Collections.emptyList(), handler.tabComplete(kills, "any", new String[0]));
            assertEquals(Collections.emptyList(), handler.tabComplete(streak, "any", new String[0]));
        }
    }
}
