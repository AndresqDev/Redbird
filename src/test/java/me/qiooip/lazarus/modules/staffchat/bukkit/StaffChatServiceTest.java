package me.qiooip.lazarus.modules.staffchat.bukkit;

import me.qiooip.lazarus.modules.staffchat.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatBroadcasts;
import me.qiooip.lazarus.modules.staffchat.support.FakeStaffChatMessages;
import me.qiooip.lazarus.modules.staffchat.support.TestStaffChatPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffChatServiceTest {

    private FakeStaffChatMessages messages;
    private FakeStaffChatBroadcasts broadcasts;
    private FakeListenerRegistrar listeners;
    private StaffChatService service;
    private TestStaffChatPlayer player;

    @BeforeEach
    void setUp() {
        this.messages = new FakeStaffChatMessages();
        this.broadcasts = new FakeStaffChatBroadcasts();
        this.listeners = new FakeListenerRegistrar();
        this.service = new StaffChatService(this.messages, this.broadcasts, this.listeners);
        this.player = new TestStaffChatPlayer("Player");
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnceAndClearsState() {
        this.service.start();
        this.service.toggleStaffChat(this.player.asPlayer());
        assertTrue(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);

        this.service.stop();

        assertFalse(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        StaffChatService failed = new StaffChatService(this.messages, this.broadcasts, this.listeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void toggleReadsLiveMessagesAndTracksPerPlayerState() {
        this.messages.prefix = "LIVE:";
        this.messages.enabled = "ON";
        this.messages.disabled = "OFF";
        TestStaffChatPlayer other = new TestStaffChatPlayer("Other");

        this.service.toggleStaffChat(this.player.asPlayer());
        assertTrue(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertFalse(this.service.isStaffChatEnabled(other.asPlayer()));
        assertEquals(Collections.singletonList("LIVE:ON"), this.player.messages());

        this.messages.prefix = "CHANGED:";
        this.messages.disabled = "OFF2";
        this.service.toggleStaffChat(this.player.asPlayer());
        assertFalse(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertEquals(java.util.Arrays.asList("LIVE:ON", "CHANGED:OFF2"), this.player.messages());
    }

    @Test
    void sendStaffChatReplacesPlaceholdersInOrderAndBroadcasts() {
        this.messages.format = "F <player> <message> <player>";

        this.service.sendStaffChat(this.player.asPlayer(), "hello <player>");

        assertEquals(Collections.singletonList("F Player hello <player> Player"), this.broadcasts.messages);
    }

    @Test
    void asyncChatDisabledDoesNothing() {
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, this.player.asPlayer(), "hello",
            new HashSet<Player>());

        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void asyncChatEnabledWithoutPermissionDisablesWithoutBroadcast() {
        this.service.toggleStaffChat(this.player.asPlayer());
        this.player.clearMessages();
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, this.player.asPlayer(), "secret",
            new HashSet<Player>());

        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertFalse(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void asyncChatEnabledWithPermissionCancelsAndSendsFormattedMessage() {
        this.player.permission("lazarus.staffchat");
        this.messages.format = "F <player> <message>";
        this.service.toggleStaffChat(this.player.asPlayer());
        AsyncPlayerChatEvent event = new AsyncPlayerChatEvent(false, this.player.asPlayer(), "hi there",
            new HashSet<Player>());

        this.service.onAsyncPlayerChat(event);

        assertTrue(event.isCancelled());
        assertTrue(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertEquals(Collections.singletonList("F Player hi there"), this.broadcasts.messages);
    }

    @Test
    void quitRemovesEnabledStateAndIgnoresDisabledPlayers() {
        this.service.toggleStaffChat(this.player.asPlayer());
        this.player.clearMessages();

        this.service.onPlayerQuit(new PlayerQuitEvent(this.player.asPlayer(), "quit"));

        assertFalse(this.service.isStaffChatEnabled(this.player.asPlayer()));
        assertTrue(this.player.messages().isEmpty());
        TestStaffChatPlayer other = new TestStaffChatPlayer("Other");
        this.service.onPlayerQuit(new PlayerQuitEvent(other.asPlayer(), "quit"));
        assertTrue(this.broadcasts.messages.isEmpty());
    }
}
