package me.qiooip.lazarus.modules.stats.bukkit.command;

import me.qiooip.lazarus.modules.stats.api.StatsApi;
import me.qiooip.lazarus.modules.stats.api.StatsMessage;
import me.qiooip.lazarus.modules.stats.support.FakeStatsMessages;
import me.qiooip.lazarus.modules.stats.support.TestBukkitServer;
import me.qiooip.lazarus.modules.stats.support.TestConsoleSender;
import me.qiooip.lazarus.modules.stats.support.TestStatsPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class StatsCommandTest {

    private StatsApi api;
    private FakeStatsMessages messages;
    private StatsCommandHandler handler;
    private TestStatsPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(StatsApi.class);
        this.messages = new FakeStatsMessages();
        this.handler = new StatsCommandHandler(this.api, this.messages);
        this.player = new TestStatsPlayer("Player");
    }

    @Test
    void consoleSenderIsBlockedBeforePermissionCheck() {
        TestConsoleSender console = new TestConsoleSender();
        this.messages.prefix = "LIVE";

        this.handler.execute(console, "stats", new String[0]);

        assertEquals(Collections.singletonList("LIVEFOR_PLAYERS_ONLY"), console.getMessages());
        TestConsoleSender permitted = new TestConsoleSender("lazarus.stats");
        this.handler.execute(permitted, "ores", new String[]{"Player"});
        assertEquals(Collections.singletonList("LIVEFOR_PLAYERS_ONLY"), permitted.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void playerWithoutPermissionGetsNoPermissionMessage() {
        this.messages.prefix = "LIVE";
        this.messages.put(StatsMessage.COMMANDS_NO_PERMISSION, "DENIED");

        this.handler.execute(this.player.asPlayer(), "stats", new String[0]);

        assertEquals(Collections.singletonList("LIVEDENIED"), this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void statsWithoutArgumentsOpensSelfInventory() {
        this.player.permission("lazarus.stats");

        this.handler.execute(this.player.asPlayer(), "stats", new String[0]);

        verify(this.api).openStatsInventory(this.player.asPlayer(), this.player.asPlayer());
        assertTrue(this.player.messages().isEmpty());
        this.player.clearMessages();
        this.handler.execute(this.player.asPlayer(), "ores", new String[]{"ignored"});
        assertEquals(Collections.emptyList(), this.player.messages());
    }

    @Test
    void statsWithTargetLooksUpOnlinePlayerAndReportsMissing() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            this.player.permission("lazarus.stats");
            TestStatsPlayer target = new TestStatsPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            when(server.server().getPlayer("Ghost")).thenReturn(null);
            this.messages.prefix = "LIVE";

            this.handler.execute(this.player.asPlayer(), "stats", new String[]{"Target", "ignored"});

            verify(this.api).openStatsInventory(this.player.asPlayer(), target.asPlayer());
            assertEquals(Collections.emptyList(), this.player.messages());

            this.handler.execute(this.player.asPlayer(), "stats", new String[]{"Ghost"});
            assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.player.messages());
        }
    }

    @Test
    void rconLikeSenderWithPermissionCastsToPlayerAndFailsLikeLegacy() {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.stats")).thenReturn(true);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(sender, "stats", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void tabCompleteFiltersPermissionAndEmptyArguments() {
        assertEquals(Collections.emptyList(), this.handler.tabComplete(this.player.asPlayer(), "stats", new String[0]));
        assertEquals(Collections.emptyList(), this.handler.tabComplete(this.player.asPlayer(), "stats", new String[]{""}));
        this.player.permission("lazarus.stats");
        assertEquals(Collections.emptyList(), this.handler.tabComplete(this.player.asPlayer(), "stats", new String[0]));
    }
}
