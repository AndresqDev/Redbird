package me.qiooip.lazarus.modules.messaging.bukkit.command;

import me.qiooip.lazarus.modules.messaging.api.MessagingApi;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingFormatter;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingMessages;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingServer;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingVanish;
import me.qiooip.lazarus.modules.messaging.support.TestConsoleSender;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MessagingCommandsTest {

    private MessagingApi api;
    private FakeMessagingMessages messages;
    private FakeMessagingFormatter formatter;
    private FakeMessagingServer server;
    private FakeMessagingVanish vanish;
    private MessageCommandHandler message;
    private ReplyCommandHandler reply;
    private SocialSpyCommandHandler socialSpy;
    private ToggleMessagesCommandHandler toggleMessages;
    private ToggleSoundsCommandHandler toggleSounds;
    private TestMessagingPlayer sender;
    private TestMessagingPlayer target;

    @BeforeEach
    void setUp() {
        this.api = mock(MessagingApi.class);
        this.messages = new FakeMessagingMessages();
        this.formatter = new FakeMessagingFormatter();
        this.server = new FakeMessagingServer();
        this.vanish = new FakeMessagingVanish();
        this.message = new MessageCommandHandler(this.api, this.messages, this.formatter, this.server,
            this.vanish);
        this.reply = new ReplyCommandHandler(this.api, this.messages, this.formatter);
        this.socialSpy = new SocialSpyCommandHandler(this.api, this.messages);
        this.toggleMessages = new ToggleMessagesCommandHandler(this.api, this.messages);
        this.toggleSounds = new ToggleSoundsCommandHandler(this.api, this.messages);
        this.sender = new TestMessagingPlayer("Player");
        this.target = new TestMessagingPlayer("Target");
        this.server.playersByName.put("Target", this.target.asPlayer());
    }

    @Test
    void consoleRejectedBeforeAnythingForAllCommands() {
        TestConsoleSender console = new TestConsoleSender();

        this.message.execute(console, "message", new String[]{"Target", "hi"});
        assertEquals(Collections.singletonList("PPLAYERS_ONLY"), console.getMessages());
        console.clearMessages();
        this.reply.execute(console, "reply", new String[]{"hi"});
        assertEquals(Collections.singletonList("PPLAYERS_ONLY"), console.getMessages());
        console.clearMessages();
        this.socialSpy.execute(console, "socialspy", new String[0]);
        assertEquals(Collections.singletonList("PPLAYERS_ONLY"), console.getMessages());
        console.clearMessages();
        this.toggleMessages.execute(console, "togglemessages", new String[0]);
        assertEquals(Collections.singletonList("PPLAYERS_ONLY"), console.getMessages());
        console.clearMessages();
        this.toggleSounds.execute(console, "togglesounds", new String[0]);
        assertEquals(Collections.singletonList("PPLAYERS_ONLY"), console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void messageValidatesArgsOfflineVanishAndDelegates() {
        this.message.execute(this.sender.asPlayer(), "message", new String[0]);
        assertEquals(Collections.singletonList("PMSG_USAGE"), this.sender.messages());
        this.sender.clearMessages();
        this.message.execute(this.sender.asPlayer(), "message", new String[]{"Target"});
        assertEquals(Collections.singletonList("PMSG_USAGE"), this.sender.messages());
        this.sender.clearMessages();
        this.message.execute(this.sender.asPlayer(), "msg", new String[]{"Ghost", "hi"});
        assertEquals(Collections.singletonList("POFFLINE Ghost"), this.sender.messages());
        this.sender.clearMessages();

        this.vanish.vanish(this.target);
        this.message.execute(this.sender.asPlayer(), "m", new String[]{"Target", "hi"});
        assertEquals(Collections.singletonList("POFFLINE Target"), this.sender.messages());
        verifyNoInteractions(this.api);
        this.sender.clearMessages();

        this.sender.permission("lazarus.staff");
        String[] args = {"Target", "hello", "world"};
        this.message.execute(this.sender.asPlayer(), "tell", args);

        assertEquals(1, this.formatter.calls.size());
        assertEquals(args, this.formatter.calls.get(0).args);
        assertEquals(" ", this.formatter.calls.get(0).delimiter);
        assertEquals(2, this.formatter.calls.get(0).start);
        verify(this.api).sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hello world");
    }

    @Test
    void replyUsageAndDelegation() {
        this.reply.execute(this.sender.asPlayer(), "reply", new String[0]);
        assertEquals(Collections.singletonList("PREPLY_USAGE"), this.sender.messages());
        this.sender.clearMessages();

        String[] args = {"one", "two", "three"};
        this.reply.execute(this.sender.asPlayer(), "r", args);

        assertEquals(1, this.formatter.calls.size());
        assertEquals(args, this.formatter.calls.get(0).args);
        assertEquals(" ", this.formatter.calls.get(0).delimiter);
        assertEquals(1, this.formatter.calls.get(0).start);
        verify(this.api).sendReplyMessage(this.sender.asPlayer(), "one two three");
    }

    @Test
    void socialSpyPermissionAndDelegation() {
        this.socialSpy.execute(this.sender.asPlayer(), "socialspy", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), this.sender.messages());
        this.sender.clearMessages();
        verifyNoInteractions(this.api);

        this.sender.permission("lazarus.socialspy");
        this.socialSpy.execute(this.sender.asPlayer(), "chatspy", new String[]{"ignored"});
        verify(this.api).toggleSocialSpy(this.sender.asPlayer());
    }

    @Test
    void toggleMessagesAndSoundsDelegateIgnoringArguments() {
        this.toggleMessages.execute(this.sender.asPlayer(), "togglemessages", new String[0]);
        verify(this.api).toggleMessages(this.sender.asPlayer());
        this.toggleSounds.execute(this.sender.asPlayer(), "togglesounds", new String[]{"extra"});
        verify(this.api).toggleSounds(this.sender.asPlayer());
    }

    @Test
    void nonConsoleNonPlayerCastsLikeLegacyBaseCommand() {
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission(anyString())).thenReturn(true);

        assertThrows(ClassCastException.class,
            () -> this.message.execute(remote, "message", new String[]{"Target", "hi"}));
        assertThrows(ClassCastException.class,
            () -> this.reply.execute(remote, "reply", new String[]{"hi"}));
        assertThrows(ClassCastException.class,
            () -> this.socialSpy.execute(remote, "socialspy", new String[0]));
        assertThrows(ClassCastException.class,
            () -> this.toggleMessages.execute(remote, "togglemessages", new String[0]));
        assertThrows(ClassCastException.class,
            () -> this.toggleSounds.execute(remote, "togglesounds", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void tabCompletionHandlesPermissionAndEmptyArguments() {
        assertTrue(this.message.tabComplete(this.sender.asPlayer(), "message", new String[0]).isEmpty());
        assertTrue(this.reply.tabComplete(this.sender.asPlayer(), "reply", new String[0]).isEmpty());
        assertTrue(this.toggleMessages.tabComplete(this.sender.asPlayer(), "togglemessages",
            new String[0]).isEmpty());
        assertTrue(this.toggleSounds.tabComplete(this.sender.asPlayer(), "togglesounds",
            new String[0]).isEmpty());
        assertTrue(this.socialSpy.tabComplete(this.sender.asPlayer(), "socialspy",
            new String[]{""}).isEmpty());
        this.sender.permission("lazarus.socialspy");
        assertTrue(this.socialSpy.tabComplete(this.sender.asPlayer(), "socialspy",
            new String[0]).isEmpty());
        assertTrue(this.sender.messages().isEmpty());
    }
}
