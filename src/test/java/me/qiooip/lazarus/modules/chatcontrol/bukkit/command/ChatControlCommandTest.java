package me.qiooip.lazarus.modules.chatcontrol.bukkit.command;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlApi;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlMessages;
import me.qiooip.lazarus.modules.chatcontrol.support.TestConsoleSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ChatControlCommandTest {

    private ChatControlApi api;
    private FakeChatControlMessages messages;
    private ChatControlCommandHandler handler;
    private TestConsoleSender sender;

    @BeforeEach
    void setUp() {
        this.api = mock(ChatControlApi.class);
        this.messages = new FakeChatControlMessages();
        this.handler = new ChatControlCommandHandler(this.api, this.messages);
        this.sender = new TestConsoleSender("lazarus.chatcontrol");
    }

    @Test
    void permissionDeniedChecksBeforeUsage() {
        this.messages.prefix = "LIVE";
        this.messages.put(ChatControlMessage.COMMANDS_NO_PERMISSION, "DENIED");
        TestConsoleSender denied = new TestConsoleSender();

        this.handler.execute(denied, "chat", new String[0]);

        assertEquals(Collections.singletonList("LIVEDENIED"), denied.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void usageShapesPrintRawLines() {
        String[][] invalid = {new String[0], new String[]{"bogus"}, new String[]{"delay"},
            new String[]{"toggle"}, new String[]{"mute", "extra"}, new String[]{"clear", "extra"},
            new String[]{"toggle", "bogus"}, new String[]{"toggle", "foundorex"}, new String[]{"bogus", "arg"}};
        for(String[] args : invalid) {
            this.sender.clearMessages();
            this.handler.execute(this.sender, "chat", args);
            assertEquals(Arrays.asList("U1", "U2"), this.sender.getMessages());
        }
        verifyNoInteractions(this.api);
    }

    @Test
    void singleArgumentCommandsDelegateIgnoringCase() {
        this.handler.execute(this.sender, "chat", new String[]{"mute"});
        verify(this.api).toggleChat(this.sender);

        this.handler.execute(this.sender, "chat", new String[]{"CLEAR"});
        verify(this.api).clearChat(this.sender);
    }

    @Test
    void delayAndToggleDelegateIgnoringExtraArgumentsAndCase() {
        this.handler.execute(this.sender, "chat", new String[]{"DELAY", "5", "extra"});
        verify(this.api).setDelay(this.sender, "5");

        this.handler.execute(this.sender, "chat", new String[]{"toggle", "FOUNDORE", "extra"});
        verify(this.api).toggleFoundOreMessages(this.sender);
        assertTrue(this.sender.getMessages().isEmpty());
    }

    @Test
    void tabCompletionRequiresPermissionAndHandlesNoArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.handler.tabComplete(denied, "chat", new String[]{""}).isEmpty());
        assertTrue(this.handler.tabComplete(this.sender, "chat", new String[0]).isEmpty());
        assertTrue(this.sender.getMessages().isEmpty());
    }
}
