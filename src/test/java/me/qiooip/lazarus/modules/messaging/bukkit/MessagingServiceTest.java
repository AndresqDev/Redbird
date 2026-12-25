package me.qiooip.lazarus.modules.messaging.bukkit;

import me.qiooip.lazarus.modules.messaging.support.FakeListenerRegistrar;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingMessages;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingPrefix;
import me.qiooip.lazarus.modules.messaging.support.FakeMessagingServer;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingProfile;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MessagingServiceTest {

    private ProfilesApi profiles;
    private FakeMessagingMessages messages;
    private FakeMessagingPrefix prefix;
    private FakeMessagingServer server;
    private FakeListenerRegistrar listeners;
    private MessagingService service;
    private TestMessagingPlayer sender;
    private TestMessagingPlayer target;
    private TestMessagingPlayer spy;
    private TestMessagingProfile senderProfile;
    private TestMessagingProfile targetProfile;
    private TestMessagingProfile spyProfile;
    private Map<UUID, Userdata> userdata;

    @BeforeEach
    void setUp() {
        this.profiles = mock(ProfilesApi.class);
        this.userdata = new HashMap<>();
        when(this.profiles.getUserdata(any(Player.class))).thenAnswer(invocation ->
            this.userdata.get(((Player) invocation.getArgument(0)).getUniqueId()));
        this.messages = new FakeMessagingMessages();
        this.prefix = new FakeMessagingPrefix();
        this.server = new FakeMessagingServer();
        this.listeners = new FakeListenerRegistrar();
        this.service = new MessagingService(this.profiles, this.messages, this.prefix, this.server,
            this.listeners);
        this.sender = this.register("Player");
        this.target = this.register("Target");
        this.spy = this.register("Spy");
        this.server.playersByUuid.put(this.sender.getUniqueId(), this.sender.asPlayer());
        this.server.playersByUuid.put(this.target.getUniqueId(), this.target.asPlayer());
        this.server.playersByUuid.put(this.spy.getUniqueId(), this.spy.asPlayer());
        this.server.playersByName.put("Player", this.sender.asPlayer());
        this.server.playersByName.put("Target", this.target.asPlayer());
    }

    private TestMessagingPlayer register(String name) {
        TestMessagingPlayer player = new TestMessagingPlayer(name);
        TestMessagingProfile profile = new TestMessagingProfile();
        this.userdata.put(player.getUniqueId(), profile.asUserdata());
        if(name.equals("Player")) {
            this.senderProfile = profile;
        } else if(name.equals("Target")) {
            this.targetProfile = profile;
        } else if(name.equals("Spy")) {
            this.spyProfile = profile;
        }
        return player;
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    @Test
    void startRegistersListenerAndStopUnregistersOnceAndClearsState() {
        this.service.start();
        this.service.toggleSocialSpy(this.spy.asPlayer());
        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hi");
        this.spy.clearMessages();
        this.sender.clearMessages();

        this.service.stop();

        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "after");
        assertTrue(this.spy.messages().isEmpty());
        this.spy.clearMessages();
        this.service.toggleSocialSpy(this.spy.asPlayer());
        assertEquals(Collections.singletonList("PSPY_ON"), this.spy.messages());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        MessagingService failed = new MessagingService(this.profiles, this.messages, this.prefix,
            this.server, this.listeners);
        try {
            failed.start();
        } catch(IllegalStateException ignored) {
        }
        failed.stop();
        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void sendMessageFormatsBothSidesSetsRepliesAndPlaysSound() {
        this.prefix.prefixes.put("Target", "T:");
        this.prefix.prefixes.put("Player", "S:");

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hello");

        assertEquals(Collections.singletonList("TO T:Target: hello"), this.sender.messages());
        assertEquals(Collections.singletonList("FROM S:Player: hello"), this.target.messages());
        assertEquals(1, this.target.sounds().size());
        assertEquals(Sound.NOTE_PIANO, this.target.sounds().get(0).sound);
        assertEquals(1.0F, this.target.sounds().get(0).volume);
        assertEquals(1.0F, this.target.sounds().get(0).pitch);

        this.service.sendReplyMessage(this.target.asPlayer(), "back");

        assertEquals("TO S:Player: back", this.target.messages().get(1));
        assertEquals("FROM T:Target: back", this.sender.messages().get(1));
        assertEquals(1, this.sender.sounds().size());
    }

    @Test
    void socialSpyReceivesFormattedMessagesAndTogglesMessages() {
        this.service.toggleSocialSpy(this.spy.asPlayer());
        assertTrue(this.service.isSocialSpying(this.spy.asPlayer()));
        assertEquals(Collections.singletonList("PSPY_ON"), this.spy.messages());
        this.spy.clearMessages();

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "secret");
        assertEquals(Collections.singletonList("SPY Player Target secret"), this.spy.messages());

        this.spy.clearMessages();
        this.service.toggleSocialSpy(this.spy.asPlayer());
        assertFalse(this.service.isSocialSpying(this.spy.asPlayer()));
        assertEquals(Collections.singletonList("PSPY_OFF"), this.spy.messages());
        this.spy.clearMessages();
        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hidden");
        assertTrue(this.spy.messages().isEmpty());
    }

    @Test
    void socialSpyWithOfflinePlayerThrowsLegacyNpe() {
        this.service.toggleSocialSpy(this.spy.asPlayer());
        this.server.playersByUuid.remove(this.spy.getUniqueId());

        assertThrows(NullPointerException.class,
            () -> this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "boom"));
    }

    @Test
    void targetMessagesDisabledBlocksDeliveryAndReplies() {
        this.targetProfile.settings.setMessages(false);

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hello");

        assertEquals(Collections.singletonList("PDISABLED Target"), this.sender.messages());
        assertTrue(this.target.messages().isEmpty());
        assertTrue(this.target.sounds().isEmpty());

        this.sender.clearMessages();
        this.service.sendReplyMessage(this.sender.asPlayer(), "again");
        assertEquals(Collections.singletonList("PNOBODY"), this.sender.messages());
        assertTrue(this.target.messages().isEmpty());
    }

    @Test
    void targetIgnoringSenderRepliesOnlyToSenderWithoutSoundOrReplyState() {
        this.targetProfile.ignore(this.sender);

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hello");

        assertEquals(Collections.singletonList("TO R:Target: hello"), this.sender.messages());
        assertTrue(this.target.messages().isEmpty());
        assertTrue(this.target.sounds().isEmpty());

        this.sender.clearMessages();
        this.service.sendReplyMessage(this.sender.asPlayer(), "again");
        assertEquals(Collections.singletonList("PNOBODY"), this.sender.messages());
    }

    @Test
    void targetSoundsDisabledStillDeliversMessagesAndSetsReplies() {
        this.targetProfile.settings.setSounds(false);

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "quiet");

        assertEquals(Collections.singletonList("TO R:Target: quiet"), this.sender.messages());
        assertEquals(Collections.singletonList("FROM R:Player: quiet"), this.target.messages());
        assertTrue(this.target.sounds().isEmpty());

        this.service.sendReplyMessage(this.target.asPlayer(), "reply");
        assertEquals("TO R:Player: reply", this.target.messages().get(1));
        assertEquals("FROM R:Target: reply", this.sender.messages().get(1));
    }

    @Test
    void replyWithoutTargetRespondsNobodyAndClearsStaleReply() {
        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "hello");
        this.target.clearMessages();
        this.sender.clearMessages();
        this.server.playersByUuid.remove(this.target.getUniqueId());

        this.service.sendReplyMessage(this.sender.asPlayer(), "lost");

        assertEquals(Collections.singletonList("PNOBODY"), this.sender.messages());
        assertTrue(this.target.messages().isEmpty());

        this.sender.clearMessages();
        this.server.playersByUuid.put(this.target.getUniqueId(), this.target.asPlayer());
        this.service.sendReplyMessage(this.sender.asPlayer(), "after");

        assertEquals(Collections.singletonList("PNOBODY"), this.sender.messages());
        assertTrue(this.target.messages().isEmpty());
    }

    @Test
    void toggleMessagesAndSoundsReadAndWriteSettingsWithLiveMessages() {
        this.service.toggleMessages(this.sender.asPlayer());
        assertFalse(this.senderProfile.settings.isMessages());
        assertEquals("PMSG_OFF", this.sender.messages().get(0));
        this.service.toggleMessages(this.sender.asPlayer());
        assertTrue(this.senderProfile.settings.isMessages());
        assertEquals("PMSG_ON", this.sender.messages().get(1));

        this.messages.prefix = "LIVE";
        this.messages.put(me.qiooip.lazarus.modules.messaging.api.MessagingMessage.TOGGLE_SOUNDS_TOGGLED_OFF, "SOFF");
        this.service.toggleSounds(this.sender.asPlayer());
        assertFalse(this.senderProfile.settings.isSounds());
        assertEquals("LIVESOFF", this.sender.messages().get(2));
        this.service.toggleSounds(this.sender.asPlayer());
        assertTrue(this.senderProfile.settings.isSounds());
        assertEquals("LIVESOUND_ON", this.sender.messages().get(3));
    }

    @Test
    void quitRemovesRepliesAndSocialSpy() {
        this.service.toggleSocialSpy(this.spy.asPlayer());
        this.service.sendMessage(this.sender.asPlayer(), this.spy.asPlayer(), "one");
        this.spy.clearMessages();

        this.service.onPlayerQuit(new PlayerQuitEvent(this.spy.asPlayer(), "quit"));

        this.service.sendMessage(this.sender.asPlayer(), this.target.asPlayer(), "two");
        assertTrue(this.spy.messages().isEmpty());
        this.service.sendReplyMessage(this.spy.asPlayer(), "after quit");
        assertEquals(Collections.singletonList("PNOBODY"), this.spy.messages());
    }
}
