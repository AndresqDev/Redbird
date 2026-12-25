package me.qiooip.lazarus.modules.purge.bukkit.command;

import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.support.FakePurgeDurationParser;
import me.qiooip.lazarus.modules.purge.support.FakePurgeMessages;
import me.qiooip.lazarus.modules.purge.support.FakePurgeServer;
import me.qiooip.lazarus.modules.purge.support.TestConsoleSender;
import me.qiooip.lazarus.modules.purge.support.TestPurgePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PurgeCommandTest {

    private PurgeApi api;
    private FakePurgeMessages messages;
    private FakePurgeDurationParser parser;
    private FakePurgeServer server;
    private PurgeCommandHandler handler;
    private TestPurgePlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(PurgeApi.class);
        this.messages = new FakePurgeMessages();
        this.parser = new FakePurgeDurationParser().put("1", 1).put("2", 2).put("bad", -1);
        this.server = new FakePurgeServer();
        this.handler = new PurgeCommandHandler(this.api, this.messages, this.parser, this.server);
        this.player = new TestPurgePlayer("Admin").permission("lazarus.purge");
    }

    @Test
    void missingPermissionRejectedBeforeParsingOrApi() {
        TestPurgePlayer denied = new TestPurgePlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "purge", new String[]{"start", "1", "2"}));
        assertEquals(Collections.singletonList("P" + PurgeMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        TestConsoleSender console = new TestConsoleSender();
        this.handler.execute(console, "purge", new String[0]);
        assertEquals(Collections.singletonList("P" + PurgeMessage.COMMANDS_NO_PERMISSION),
            console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.parser.parsed.isEmpty());
    }

    @Test
    void stopCallsApiCaseInsensitively() {
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"STOP"});
        verify(this.api).stopPurge(this.player.asPlayer());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void validStartParsesBothDurationsAndCallsApi() {
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"START", "1", "2"});
        assertEquals(Arrays.asList("1", "2"), this.parser.parsed);
        verify(this.api).startPrePurgeTask(this.player.asPlayer(), 1, 2);
    }

    @Test
    void invalidDurationsSendKitPrefixMessageAndDoNotCallApi() {
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"start", "bad", "2"});
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"start", "1", "bad"});
        assertEquals(Arrays.asList("bad", "2", "1", "bad"), this.parser.parsed);
        assertEquals(Arrays.asList("K" + PurgeMessage.COMMANDS_INVALID_DURATION,
            "K" + PurgeMessage.COMMANDS_INVALID_DURATION), this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void usageSentForWrongArityOrUnknownSubcommand() {
        this.handler.execute(this.player.asPlayer(), "purge", new String[0]);
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"start", "1"});
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"stop", "extra"});
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"start", "1", "2", "3"});
        this.handler.execute(this.player.asPlayer(), "purge", new String[]{"unknown", "1", "2"});
        assertEquals(10, this.player.messages().size());
        assertEquals(Arrays.asList("U1", "U2", "U1", "U2", "U1", "U2", "U1", "U2", "U1", "U2"),
            this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void consoleWithPermissionRunsStopAndStartWithoutCast() {
        TestConsoleSender console = new TestConsoleSender("lazarus.purge");
        this.handler.execute(console, "purge", new String[]{"stop"});
        verify(this.api).stopPurge(console);
        this.handler.execute(console, "purge", new String[]{"start", "1", "2"});
        verify(this.api).startPrePurgeTask(console, 1, 2);
        assertTrue(console.getMessages().isEmpty());
    }

    @Test
    void tabCompletionRequiresPermissionAndListsOnlinePlayers() {
        TestPurgePlayer viewer = this.player;
        TestPurgePlayer alice = new TestPurgePlayer("Alice");
        TestPurgePlayer bob = new TestPurgePlayer("bob");
        TestPurgePlayer hidden = new TestPurgePlayer("alice2");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer(),
            hidden.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(this.handler.tabComplete(new TestPurgePlayer("Denied").asPlayer(),
            "purge", new String[]{""}).isEmpty());
        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "purge", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "purge", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "purge", new String[]{"start", "b"}));
        assertEquals(Arrays.asList("Alice", "alice2", "bob"), this.handler.tabComplete(
            new TestConsoleSender("lazarus.purge"), "purge", new String[]{""}));
    }
}
