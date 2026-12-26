package me.qiooip.lazarus.modules.chat.bukkit;

import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.support.FakeChatBroadcasts;
import me.qiooip.lazarus.modules.chat.support.FakeChatColors;
import me.qiooip.lazarus.modules.chat.support.FakeChatCooldown;
import me.qiooip.lazarus.modules.chat.support.FakeChatFaction;
import me.qiooip.lazarus.modules.chat.support.FakeChatFactions;
import me.qiooip.lazarus.modules.chat.support.FakeChatListenerRegistrar;
import me.qiooip.lazarus.modules.chat.support.FakeChatMessages;
import me.qiooip.lazarus.modules.chat.support.FakeChatProfile;
import me.qiooip.lazarus.modules.chat.support.FakeChatProfiles;
import me.qiooip.lazarus.modules.chat.support.FakeChatRanks;
import me.qiooip.lazarus.modules.chat.support.FakeChatServer;
import me.qiooip.lazarus.modules.chat.support.FakeChatSettings;
import me.qiooip.lazarus.modules.chat.support.FakeChatTimers;
import me.qiooip.lazarus.modules.chat.support.TestChatConsole;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatServiceTest {

    private FakeChatSettings settings;
    private FakeChatMessages messages;
    private FakeChatRanks ranks;
    private FakeChatColors colors;
    private FakeChatFactions factions;
    private FakeChatProfiles profiles;
    private FakeChatServer server;
    private FakeChatBroadcasts broadcasts;
    private FakeChatTimers timers;
    private FakeChatListenerRegistrar listeners;
    private TestChatConsole console;
    private TestChatPlayer player;
    private TestChatPlayer other;
    private TestChatPlayer staff;
    private TestChatPlayer hidden;
    private TestChatPlayer ignorer;
    private ChatService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeChatSettings();
        this.messages = new FakeChatMessages();
        this.ranks = new FakeChatRanks();
        this.colors = new FakeChatColors();
        this.factions = new FakeChatFactions();
        this.profiles = new FakeChatProfiles();
        this.server = new FakeChatServer();
        this.broadcasts = new FakeChatBroadcasts();
        this.timers = new FakeChatTimers();
        this.listeners = new FakeChatListenerRegistrar();
        this.console = new TestChatConsole();
        this.server.console = this.console;
        this.player = new TestChatPlayer("Player");
        this.other = new TestChatPlayer("Other");
        this.staff = new TestChatPlayer("Staff");
        this.hidden = new TestChatPlayer("Hidden");
        this.ignorer = new TestChatPlayer("Ignorer");
        this.profiles.put(this.player.asPlayer());
        this.profiles.put(this.other.asPlayer());
        this.profiles.put(this.staff.asPlayer());
        this.profiles.put(this.hidden.asPlayer());
        this.profiles.put(this.ignorer.asPlayer());
        this.service = this.newService();
    }

    @AfterEach
    void tearDown() {
        this.service.stop();
    }

    private ChatService newService() {
        return new ChatService(this.settings, this.messages, this.ranks, this.colors,
            this.factions, this.profiles, this.server, this.broadcasts, this.timers,
            this.listeners);
    }

    private ChatService newService(FakeChatListenerRegistrar registrar) {
        return new ChatService(this.settings, this.messages, this.ranks, this.colors,
            this.factions, this.profiles, this.server, this.broadcasts, this.timers,
            registrar);
    }

    private AsyncPlayerChatEvent event(TestChatPlayer sender, String message, TestChatPlayer... recipients) {
        Set<org.bukkit.entity.Player> set = new LinkedHashSet<>();
        for(TestChatPlayer recipient : recipients) {
            set.add(recipient.asPlayer());
        }
        return new AsyncPlayerChatEvent(false, sender.asPlayer(), message, set);
    }

    @Test
    void startRegistersListenerOnceAndStopUnregistersOnce() {
        this.service.start();
        this.service.start();

        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) == this.service);

        this.service.stop();
        this.service.stop();

        assertEquals(1, this.listeners.unregistered.size());
        assertTrue(this.listeners.unregistered.get(0) == this.service);
    }

    @Test
    void stopBeforeStartAndListenerFailureDoNotUnregister() {
        this.service.stop();
        assertTrue(this.listeners.unregistered.isEmpty());

        this.listeners.failOnRegisterCall = 0;
        ChatService failed = this.newService(this.listeners);
        assertThrows(IllegalStateException.class, failed::start);
        failed.stop();

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void disabledFormatReturnsBeforeAnySideEffect() {
        this.settings.chatFormatEnabled = false;
        AsyncPlayerChatEvent event = this.event(this.player, "hello", this.other);

        this.service.onAsyncPlayerChat(event);

        assertFalse(event.isCancelled());
        assertTrue(this.console.getMessages().isEmpty());
        assertTrue(this.other.messages().isEmpty());
        assertTrue(this.factions.lookups.isEmpty());
        assertTrue(this.profiles.lookups.isEmpty());
        assertTrue(this.ranks.calls.isEmpty());
        assertTrue(this.colors.translated.isEmpty());
        assertEquals(0, this.server.calls);
    }

    @Test
    void defaultFormatBuildsDisplayNameSendsConsoleAndRecipient() {
        AsyncPlayerChatEvent event = this.event(this.player, "hello &d", this.other);

        this.service.onAsyncPlayerChat(event);

        String expected = "\u00a76[\u00a7c*\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7ahello &d";
        assertTrue(event.isCancelled());
        assertEquals(Arrays.asList("tag", "prefix", "nameColor", "suffix", "chatColor"), this.ranks.calls);
        assertEquals(Arrays.asList("&b[T] &c[P] &ePlayer&7[S]", "&a"), this.colors.translated);
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.factions.lookups);
        assertEquals(Collections.singletonList(expected), this.console.getMessages());
        assertEquals(Collections.singletonList(expected), this.other.messages());
        assertEquals(2, this.server.calls);
        assertEquals(Collections.singletonList(this.other.asPlayer()), this.profiles.lookups);
        FakeChatProfile profile = (FakeChatProfile) this.profiles.profiles.get(this.other.asPlayer());
        assertEquals(1, profile.publicChatCalls);
        assertEquals(1, profile.ignoringCalls);
        assertEquals(Collections.singletonList(this.player.asPlayer()), profile.ignoredChecks);
    }

    @Test
    void playerDisplayNameSkipsRankDisplayPartsButStillReadsChatColor() {
        this.settings.usePlayerDisplayName = true;
        this.player.displayName("CustomName");
        AsyncPlayerChatEvent event = this.event(this.player, "hello", this.other);

        this.service.onAsyncPlayerChat(event);

        String expected = "\u00a76[\u00a7c*\u00a76] CustomName\u00a77: \u00a7ahello";
        assertEquals(Collections.singletonList(expected), this.other.messages());
        assertEquals(Collections.singletonList("chatColor"), this.ranks.calls);
        assertEquals(Collections.singletonList("&a"), this.colors.translated);
    }

    @Test
    void chatColorPermissionTranslatesOnlyTheMessage() {
        this.player.permission("lazarus.chat.color");
        AsyncPlayerChatEvent event = this.event(this.player, "&cRed &lBold", this.other);

        this.service.onAsyncPlayerChat(event);

        String expected = "\u00a76[\u00a7c*\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7a\u00a7cRed \u00a7lBold";
        assertEquals(Collections.singletonList(expected), this.other.messages());
        assertTrue(this.colors.translated.contains("&cRed &lBold"));

        this.player.revoke("lazarus.chat.color");
        this.other.clearMessages();
        this.colors.translated.clear();
        this.service.onAsyncPlayerChat(this.event(this.player, "&cRaw", this.other));
        assertEquals(Collections.singletonList(
            "\u00a76[\u00a7c*\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7a&cRaw"),
            this.other.messages());
        assertFalse(this.colors.translated.contains("&cRaw"));
    }

    @Test
    void factionFormatUsesFactionNameForConsoleThenEachRecipient() {
        FakeChatFaction faction = new FakeChatFaction();
        faction.names.put(this.console, "\u00a7cEnemyTeam");
        faction.names.put(this.other.asPlayer(), "\u00a7aAllyTeam");
        faction.names.put(this.player.asPlayer(), "\u00a7aTeam");
        this.factions.faction = faction;
        AsyncPlayerChatEvent event = this.event(this.player, "hi", this.player, this.other);

        this.service.onAsyncPlayerChat(event);

        assertEquals(Arrays.asList(this.console, this.player.asPlayer(), this.other.asPlayer()),
            faction.requests);
        assertEquals(Collections.singletonList(
            "\u00a76[\u00a7cEnemyTeam\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7ahi"),
            this.console.getMessages());
        assertEquals(Collections.singletonList(
            "\u00a76[\u00a7aTeam\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7ahi"),
            this.player.messages());
        assertEquals(Collections.singletonList(
            "\u00a76[\u00a7aAllyTeam\u00a76] \u00a7b[T] \u00a7c[P] \u00a7ePlayer\u00a77[S]\u00a77: \u00a7ahi"),
            this.other.messages());
    }

    @Test
    void visibilityIgnoreAndSelfRulesFollowLegacyShortCircuiting() {
        FakeChatProfile selfProfile = (FakeChatProfile) this.profiles.profiles.get(this.player.asPlayer());
        selfProfile.publicChat = false;
        FakeChatProfile otherProfile = (FakeChatProfile) this.profiles.profiles.get(this.other.asPlayer());
        FakeChatProfile hiddenProfile = (FakeChatProfile) this.profiles.profiles.get(this.hidden.asPlayer());
        hiddenProfile.publicChat = false;
        FakeChatProfile ignorerProfile = (FakeChatProfile) this.profiles.profiles.get(this.ignorer.asPlayer());
        ignorerProfile.ignoring.add(this.player.asPlayer());
        AsyncPlayerChatEvent event = this.event(this.player, "hello",
            this.player, this.other, this.hidden, this.ignorer);

        this.service.onAsyncPlayerChat(event);

        assertEquals(1, this.player.messages().size());
        assertEquals(1, this.other.messages().size());
        assertTrue(this.hidden.messages().isEmpty());
        assertTrue(this.ignorer.messages().isEmpty());
        assertEquals(0, selfProfile.publicChatCalls);
        assertEquals(1, selfProfile.ignoringCalls);
        assertEquals(1, otherProfile.publicChatCalls);
        assertEquals(1, hiddenProfile.publicChatCalls);
        assertEquals(1, ignorerProfile.publicChatCalls);
        assertEquals(1, ignorerProfile.ignoringCalls);

        this.player.permission("lazarus.staff");
        this.player.clearMessages();
        this.other.clearMessages();
        this.hidden.clearMessages();
        this.ignorer.clearMessages();
        otherProfile.publicChatCalls = 0;
        otherProfile.ignoringCalls = 0;
        hiddenProfile.publicChatCalls = 0;
        hiddenProfile.ignoringCalls = 0;
        ignorerProfile.publicChatCalls = 0;
        ignorerProfile.ignoringCalls = 0;

        this.service.onAsyncPlayerChat(this.event(this.player, "staff",
            this.player, this.other, this.hidden, this.ignorer));

        assertEquals(1, this.player.messages().size());
        assertEquals(1, this.other.messages().size());
        assertEquals(1, this.hidden.messages().size());
        assertTrue(this.ignorer.messages().isEmpty());
        assertEquals(0, otherProfile.publicChatCalls);
        assertEquals(0, hiddenProfile.publicChatCalls);
        assertEquals(0, ignorerProfile.publicChatCalls);
        assertEquals(1, ignorerProfile.ignoringCalls);
    }

    @Test
    void selfRecipientIsSkippedWhenIgnoringSelfAndProfileNullFailsLikeLegacy() {
        FakeChatProfile selfProfile = (FakeChatProfile) this.profiles.profiles.get(this.player.asPlayer());
        selfProfile.ignoring.add(this.player.asPlayer());

        this.service.onAsyncPlayerChat(this.event(this.player, "hi", this.player));

        assertTrue(this.player.messages().isEmpty());

        this.profiles.profiles.remove(this.other.asPlayer());
        assertThrows(NullPointerException.class,
            () -> this.service.onAsyncPlayerChat(this.event(this.player, "hi", this.other)));
    }

    @Test
    void settingsAndRankFieldsAreReadLiveOnEachEvent() {
        this.settings.chatFormat = "\u00a7e<displayName>\u00a7f \u00a7e";
        this.ranks.tag = "";
        this.ranks.prefix = "[P] ";
        this.ranks.nameColor = "";
        this.ranks.suffix = "";
        this.ranks.chatColor = "";
        this.service.onAsyncPlayerChat(this.event(this.player, "one", this.other));
        assertEquals(Collections.singletonList("\u00a7e[P] Player\u00a7f \u00a7eone"),
            this.other.messages());

        this.other.clearMessages();
        this.settings.chatFormat = "&c<displayName>: ";
        this.ranks.prefix = "NEW ";
        this.service.onAsyncPlayerChat(this.event(this.player, "two", this.other));
        assertEquals(Collections.singletonList("&cNEW Player: two"), this.other.messages());
    }

    @Test
    void eventHandlerAnnotationMatchesLegacy() throws Exception {
        Method method = ChatService.class.getMethod("onAsyncPlayerChat", AsyncPlayerChatEvent.class);
        EventHandler annotation = method.getAnnotation(EventHandler.class);

        assertTrue(annotation.ignoreCancelled());
        assertEquals(EventPriority.MONITOR, annotation.priority());
    }

    @Test
    void prefixDelegatesRawToRanksWithoutTranslation() {
        String prefix = this.service.prefix(this.player.asPlayer());

        assertEquals("&c[P] ", prefix);
        assertEquals(Collections.singletonList("prefix"), this.ranks.calls);
        assertTrue(this.colors.translated.isEmpty());
    }

    @Test
    void lffStopsWhenPlayerAlreadyInFaction() {
        this.factions.faction = new FakeChatFaction();
        this.messages.prefix = "P:";
        this.messages.put(ChatMessage.LFF_COMMAND_ALREADY_IN_FACTION, "IN_FACTION");

        this.service.performLffCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("P:IN_FACTION"), this.player.messages());
        assertEquals(Collections.singletonList(this.player.asPlayer()), this.factions.lookups);
        assertEquals(0, this.timers.calls);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.ranks.calls.isEmpty());
    }

    @Test
    void lffActiveCooldownReplacesSecondsAndDoesNotActivateAgain() {
        this.messages.prefix = "P:";
        this.messages.put(ChatMessage.LFF_COMMAND_COOLDOWN, "WAIT <seconds>");
        this.timers.cooldown.active = true;
        this.timers.cooldown.timeLeft = "42.5";

        this.service.performLffCommand(this.player.asPlayer());

        assertEquals(Collections.singletonList("P:WAIT 42.5"), this.player.messages());
        assertEquals(1, this.timers.calls);
        assertEquals(Collections.singletonList("LFF"), this.timers.cooldown.activeChecks);
        assertEquals(Collections.singletonList("LFF"), this.timers.cooldown.timeLeftChecks);
        assertTrue(this.timers.cooldown.activations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertTrue(this.ranks.calls.isEmpty());
    }

    @Test
    void lffBroadcastsLinesWithRawPrefixAndActivatesCooldown() {
        this.messages.prefix = "P:";
        this.messages.put(ChatMessage.LFF_COMMAND_COOLDOWN_EXPIRED, "EXPIRED");
        this.messages.lffLines = Arrays.asList("one <player> <rankPrefix>", "two <player>");
        this.settings.lffCommandCooldown = 17;
        this.ranks.prefix = "&c[R] ";

        this.service.performLffCommand(this.player.asPlayer());

        assertEquals(Arrays.asList("one Player &c[R] ", "two Player"), this.broadcasts.messages);
        assertEquals(1, this.timers.calls);
        assertEquals(Collections.singletonList("LFF"), this.timers.cooldown.activeChecks);
        assertTrue(this.timers.cooldown.timeLeftChecks.isEmpty());
        assertEquals(1, this.timers.cooldown.activations.size());
        FakeChatCooldown.Activation activation = this.timers.cooldown.activations.get(0);
        assertTrue(activation.player == this.player.asPlayer());
        assertEquals("LFF", activation.name);
        assertEquals(17, activation.delay);
        assertEquals("P:EXPIRED", activation.message);
        assertEquals(Collections.singletonList("prefix"), this.ranks.calls);
        assertTrue(this.colors.translated.isEmpty());
        assertTrue(this.player.messages().isEmpty());
    }
}
