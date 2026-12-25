package me.qiooip.lazarus.modules.chatcontrol.bukkit;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlBroadcasts;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlCooldowns;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlFormatter;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlMessages;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlServer;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeChatControlSettings;
import me.qiooip.lazarus.modules.chatcontrol.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.chatcontrol.support.TestChatControlPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatControlServiceTest {

    private FakeChatControlSettings settings;
    private FakeChatControlMessages messages;
    private FakeChatControlFormatter formatter;
    private FakeChatControlBroadcasts broadcasts;
    private FakeChatControlServer server;
    private FakeChatControlCooldowns cooldowns;
    private FakeListenerRegistrar listeners;
    private ChatControlService service;
    private TestChatControlPlayer player;
    private TestChatControlPlayer admin;

    @BeforeEach
    void setUp() {
        this.settings = new FakeChatControlSettings();
        this.messages = new FakeChatControlMessages();
        this.formatter = new FakeChatControlFormatter();
        this.broadcasts = new FakeChatControlBroadcasts();
        this.server = new FakeChatControlServer();
        this.cooldowns = new FakeChatControlCooldowns();
        this.listeners = new FakeListenerRegistrar();
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);
        this.player = new TestChatControlPlayer("Player");
        this.admin = new TestChatControlPlayer("Admin");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private AsyncPlayerChatEvent event(String message) {
        return new AsyncPlayerChatEvent(false, this.player.asPlayer(), message, new HashSet<Player>());
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnce() {
        this.service.start();
        assertEquals(1, this.listeners.registered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        ChatControlService failed = new ChatControlService(this.settings, this.messages, this.formatter,
            this.broadcasts, this.server, this.cooldowns, this.listeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void initialDelayComesFromSettingsAtConstruction() {
        this.settings.defaultDelay = 3;
        ChatControlService delayed = new ChatControlService(this.settings, this.messages, this.formatter,
            this.broadcasts, this.server, this.cooldowns, this.listeners);

        delayed.onAsyncPlayerChat(this.event("hello"));

        assertEquals(1, this.cooldowns.activations.size());
        assertEquals("CHAT", this.cooldowns.activations.get(0).name);
        assertEquals(3, this.cooldowns.activations.get(0).delay);
        delayed.stop();
    }

    @Test
    void toggleChatBroadcastsLiveMessagesWithSenderName() {
        this.service.toggleChat(this.admin.asPlayer());
        assertEquals(1, this.broadcasts.messages.size());
        assertEquals("PMUTED Admin", this.broadcasts.messages.get(0));

        this.messages.prefix = "LIVE:";
        this.messages.put(ChatControlMessage.CHAT_UNMUTED, "UNMUTED2 <player>");
        this.service.toggleChat(this.admin.asPlayer());

        assertEquals("LIVE:UNMUTED2 Admin", this.broadcasts.messages.get(1));
        this.service.toggleChat(this.admin.asPlayer());
        assertEquals("LIVE:MUTED Admin", this.broadcasts.messages.get(2));
    }

    @Test
    void setDelayRejectsInvalidDurationAndKeepsPreviousDelay() {
        this.formatter.parseResult = -1;

        this.service.setDelay(this.admin.asPlayer(), "bad");

        assertEquals(1, this.formatter.parsed.size());
        assertEquals("bad", this.formatter.parsed.get(0));
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(java.util.Collections.singletonList("PINVALID_DURATION"), this.admin.messages());
        this.service.onAsyncPlayerChat(this.event("hello"));
        assertTrue(this.cooldowns.activations.isEmpty());
    }

    @Test
    void setDelayUpdatesDelayAndBroadcastsFormattedDuration() {
        this.formatter.parseResult = 5;
        this.formatter.formattedDuration = "5 seconds";

        this.service.setDelay(this.admin.asPlayer(), "5s");

        assertEquals("5s", this.formatter.parsed.get(0));
        assertEquals(5000L, this.formatter.formattedMillis.get(0));
        assertEquals(1, this.broadcasts.messages.size());
        assertEquals("PDELAY 5 seconds", this.broadcasts.messages.get(0));
        this.service.onAsyncPlayerChat(this.event("hello"));
        assertEquals(1, this.cooldowns.activations.size());
        assertEquals(5, this.cooldowns.activations.get(0).delay);
    }

    @Test
    void setDelayAcceptsZero() {
        this.formatter.parseResult = 0;
        this.formatter.formattedDuration = "0 seconds";

        this.service.setDelay(this.admin.asPlayer(), "0s");

        assertEquals(0L, this.formatter.formattedMillis.get(0));
        assertEquals("PDELAY 0 seconds", this.broadcasts.messages.get(0));
        this.service.onAsyncPlayerChat(this.event("hello"));
        assertTrue(this.cooldowns.activations.isEmpty());
        assertTrue(this.cooldowns.isActiveCalls == 0);
    }

    @Test
    void toggleFoundOreMessagesTogglesStateAndUsesLiveMessages() {
        assertTrue(this.service.isShowFoundOre());

        this.service.toggleFoundOreMessages(this.admin.asPlayer());
        assertFalse(this.service.isShowFoundOre());
        assertEquals(java.util.Collections.singletonList("PFOUNDORE_OFF"), this.admin.messages());

        this.messages.prefix = "LIVE:";
        this.messages.put(ChatControlMessage.CHAT_FOUNDORE_ENABLED, "ON2");
        this.service.toggleFoundOreMessages(this.admin.asPlayer());
        assertTrue(this.service.isShowFoundOre());
        assertEquals(java.util.Arrays.asList("PFOUNDORE_OFF", "LIVE:ON2"), this.admin.messages());
    }

    @Test
    void clearChatSendsHundredNewlinesOnlyToNonBypassAndBroadcasts() {
        TestChatControlPlayer bypass = new TestChatControlPlayer("Bypass")
            .permission("lazarus.chatcontrol.clear.bypass");
        this.server.onlinePlayers.add(this.player.asPlayer());
        this.server.onlinePlayers.add(bypass.asPlayer());

        this.service.clearChat(this.admin.asPlayer());

        assertEquals(100, this.player.messages().size());
        for(String line : this.player.messages()) {
            assertEquals("\n", line);
        }
        assertTrue(bypass.messages().isEmpty());
        assertEquals("PCLEAR Admin", this.broadcasts.messages.get(0));
    }

    @Test
    void chatWithoutMuteOrDelayDoesNothing() {
        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);
        assertFalse(event.isCancelled());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(0, this.cooldowns.isActiveCalls);
        assertTrue(this.cooldowns.activations.isEmpty());
    }

    @Test
    void mutedChatCancelsAndWarnsWithoutCheckingDelay() {
        this.settings.defaultDelay = 2;
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);
        this.service.toggleChat(this.admin.asPlayer());
        this.player.clearMessages();

        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);

        assertTrue(event.isCancelled());
        assertEquals(java.util.Collections.singletonList("PEVENT_MUTED"), this.player.messages());
        assertEquals(0, this.cooldowns.isActiveCalls);
        assertTrue(this.cooldowns.activations.isEmpty());
    }

    @Test
    void mutedChatWithMuteBypassFallsThroughToDelayCheck() {
        this.settings.defaultDelay = 1;
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);
        this.service.toggleChat(this.admin.asPlayer());
        this.player.permission("lazarus.chatcontrol.mute.bypass");

        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(1, this.cooldowns.activations.size());
        assertEquals(1, this.cooldowns.activations.get(0).delay);
    }

    @Test
    void delayInactiveActivatesCooldownAndAllowsMessage() {
        this.settings.defaultDelay = 3;
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);

        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(1, this.cooldowns.activations.size());
        assertEquals(this.player.asPlayer(), this.cooldowns.activations.get(0).player);
        assertEquals("CHAT", this.cooldowns.activations.get(0).name);
        assertEquals(3, this.cooldowns.activations.get(0).delay);
    }

    @Test
    void delayActiveCancelsAndWarnsWithTimeLeft() {
        this.settings.defaultDelay = 2;
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);
        this.cooldowns.active = true;
        this.cooldowns.timeLeft = "7";

        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);

        assertTrue(event.isCancelled());
        assertEquals(java.util.Collections.singletonList("PCOOLDOWN 7"), this.player.messages());
        assertEquals(1, this.cooldowns.isActiveCalls);
        assertEquals(1, this.cooldowns.getTimeLeftCalls);
        assertTrue(this.cooldowns.activations.isEmpty());
    }

    @Test
    void delayBypassSkipsCooldownCheck() {
        this.settings.defaultDelay = 2;
        this.service = new ChatControlService(this.settings, this.messages, this.formatter, this.broadcasts,
            this.server, this.cooldowns, this.listeners);
        this.cooldowns.active = true;
        this.player.permission("lazarus.chatcontrol.delay.bypass");

        AsyncPlayerChatEvent event = this.event("hello");
        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertTrue(this.player.messages().isEmpty());
        assertEquals(0, this.cooldowns.isActiveCalls);
        assertTrue(this.cooldowns.activations.isEmpty());
    }
}
