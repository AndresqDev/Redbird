package me.qiooip.lazarus.modules.chat.bukkit.command;

import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.support.FakeChatApi;
import me.qiooip.lazarus.modules.chat.support.FakeChatMessages;
import me.qiooip.lazarus.modules.chat.support.TestChatConsole;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LffCommandHandlerTest {

    private FakeChatApi api;
    private FakeChatMessages messages;
    private LffCommandHandler handler;
    private TestChatPlayer player;

    @BeforeEach
    void setUp() {
        this.api = new FakeChatApi();
        this.messages = new FakeChatMessages();
        this.handler = new LffCommandHandler(this.api, this.messages);
        this.player = new TestChatPlayer("Player");
    }

    @Test
    void consoleRejectedBeforePermission() {
        this.messages.prefix = "P:";
        this.messages.put(ChatMessage.COMMANDS_FOR_PLAYERS_ONLY, "ONLY");
        TestChatConsole console = new TestChatConsole("lazarus.lff");

        this.handler.execute(console, "lff", new String[] {"arg"});

        assertEquals(Collections.singletonList("P:ONLY"), console.getMessages());
        assertTrue(this.api.lffPlayers.isEmpty());
    }

    @Test
    void permissionDeniedChecksBeforeArguments() {
        this.messages.prefix = "P:";
        this.messages.put(ChatMessage.COMMANDS_NO_PERMISSION, "DENIED");

        this.handler.execute(this.player.asPlayer(), "lff", new String[] {"arg"});

        assertEquals(Collections.singletonList("P:DENIED"), this.player.messages());
        assertTrue(this.api.lffPlayers.isEmpty());
    }

    @Test
    void nonConsoleNonPlayerCastsLikeLegacyBaseCommand() {
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.lff")).thenReturn(true);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "lff", new String[] {"arg"}));
        assertTrue(this.api.lffPlayers.isEmpty());
    }

    @Test
    void playerWithPermissionTriggersLffIgnoringArguments() {
        this.player.permission("lazarus.lff");

        this.handler.execute(this.player.asPlayer(), "lff", new String[] {"one", "two"});

        assertEquals(Collections.singletonList(this.player.asPlayer()), this.api.lffPlayers);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void tabCompleteReturnsNullToUseBukkitBaseBehavior() {
        assertNull(this.handler.tabComplete(this.player.asPlayer(), "lff", new String[0]));
        assertNull(this.handler.tabComplete(this.player.asPlayer(), "lff", new String[] {"x"}));
    }

    @Test
    void messagesReadLivePrefixAndMessageFields() {
        this.player.permission("lazarus.lff");
        this.messages.prefix = "LIVE:";
        this.messages.put(ChatMessage.COMMANDS_NO_PERMISSION, "DENIED");
        TestChatPlayer denied = new TestChatPlayer("Denied");

        this.handler.execute(denied.asPlayer(), "lff", new String[0]);
        assertEquals(Arrays.asList("LIVE:DENIED"), denied.messages());

        this.messages.prefix = "NEW:";
        this.messages.put(ChatMessage.COMMANDS_NO_PERMISSION, "NO");
        this.handler.execute(denied.asPlayer(), "lff", new String[0]);
        assertEquals(Arrays.asList("LIVE:DENIED", "NEW:NO"), denied.messages());
    }
}
