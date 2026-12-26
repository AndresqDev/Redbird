package me.qiooip.lazarus.modules.chat.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyChatBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyChatColors;
import me.qiooip.lazarus.compat.lazarus.LegacyChatFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyChatMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyChatProfiles;
import me.qiooip.lazarus.compat.lazarus.LegacyChatServer;
import me.qiooip.lazarus.compat.lazarus.LegacyChatSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyChatTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyDynamicChat;
import me.qiooip.lazarus.compat.lazarus.LegacyMessagingPrefix;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimChatPrefix;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.chat.api.ChatFaction;
import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.api.ChatProfile;
import me.qiooip.lazarus.modules.chat.support.FakeChatApi;
import me.qiooip.lazarus.modules.chat.support.TestChatBukkitServer;
import me.qiooip.lazarus.modules.chat.support.TestChatPlayer;
import me.qiooip.lazarus.modules.profiles.api.ProfilesApi;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyChatAdaptersTest {

    @Test
    void settingsReadLiveConfigFields() {
        boolean oldEnabled = Config.CHAT_FORMAT_ENABLED;
        boolean oldDisplay = Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME;
        String oldFormat = Config.CHAT_FORMAT;
        String oldFaction = Config.CHAT_FORMAT_WITH_FACTION;
        int oldCooldown = Config.LFF_COMMAND_COOLDOWN;
        try {
            Config.CHAT_FORMAT_ENABLED = true;
            Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME = true;
            Config.CHAT_FORMAT = "F1";
            Config.CHAT_FORMAT_WITH_FACTION = "FF1";
            Config.LFF_COMMAND_COOLDOWN = 9;
            LegacyChatSettings settings = new LegacyChatSettings();

            assertTrue(settings.chatFormatEnabled());
            assertTrue(settings.usePlayerDisplayName());
            assertEquals("F1", settings.chatFormat());
            assertEquals("FF1", settings.chatFormatWithFaction());
            assertEquals(9, settings.lffCommandCooldown());

            Config.CHAT_FORMAT_ENABLED = false;
            Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME = false;
            Config.CHAT_FORMAT = "F2";
            Config.CHAT_FORMAT_WITH_FACTION = "FF2";
            Config.LFF_COMMAND_COOLDOWN = 0;

            assertEquals(false, settings.chatFormatEnabled());
            assertEquals(false, settings.usePlayerDisplayName());
            assertEquals("F2", settings.chatFormat());
            assertEquals("FF2", settings.chatFormatWithFaction());
            assertEquals(0, settings.lffCommandCooldown());
        } finally {
            Config.CHAT_FORMAT_ENABLED = oldEnabled;
            Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME = oldDisplay;
            Config.CHAT_FORMAT = oldFormat;
            Config.CHAT_FORMAT_WITH_FACTION = oldFaction;
            Config.LFF_COMMAND_COOLDOWN = oldCooldown;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndLffList() throws Exception {
        String oldPrefix = Language.PREFIX;
        List<String> oldLff = Language.LFF_COMMAND_MESSAGE;
        Map<String, Object> oldValues = new HashMap<>();
        try {
            Language.PREFIX = "LP";
            List<String> lff = new ArrayList<>(Arrays.asList("l1", "l2"));
            Language.LFF_COMMAND_MESSAGE = lff;
            for(ChatMessage message : ChatMessage.values()) {
                Field field = Language.class.getField(message.name());
                oldValues.put(message.name(), field.get(null));
                field.set(null, "V:" + message.name());
            }
            LegacyChatMessages messages = new LegacyChatMessages();

            assertEquals("LP", messages.prefix());
            assertSame(lff, messages.lffCommandMessage());
            for(ChatMessage message : ChatMessage.values()) {
                assertEquals("V:" + message.name(), messages.message(message));
            }

            Language.PREFIX = "CHANGED";
            List<String> changedLff = Collections.singletonList("changed");
            Language.LFF_COMMAND_MESSAGE = changedLff;
            Language.class.getField(ChatMessage.LFF_COMMAND_COOLDOWN.name()).set(null, "UPDATED");
            assertEquals("CHANGED", messages.prefix());
            assertSame(changedLff, messages.lffCommandMessage());
            assertEquals("UPDATED", messages.message(ChatMessage.LFF_COMMAND_COOLDOWN));
        } finally {
            Language.PREFIX = oldPrefix;
            Language.LFF_COMMAND_MESSAGE = oldLff;
            for(Map.Entry<String, Object> entry : oldValues.entrySet()) {
                Language.class.getField(entry.getKey()).set(null, entry.getValue());
            }
        }
    }

    @Test
    void colorsDelegateToLegacyTranslation() {
        assertEquals("\u00a7aHello \u00a7lThere", new LegacyChatColors().translate("&aHello &lThere"));
    }

    @Test
    void factionsDelegateToFactionsManagerAndExposeRecipientName() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            FactionsManager manager = mock(FactionsManager.class);
            PlayerFaction faction = mock(PlayerFaction.class);
            TestChatPlayer player = new TestChatPlayer("Player");
            TestChatPlayer recipient = new TestChatPlayer("Recipient");
            Player console = mock(Player.class);
            when(manager.getPlayerFaction(player.asPlayer())).thenReturn(faction, (PlayerFaction) null);
            when(faction.getName(recipient.asPlayer())).thenReturn("\u00a7aTeam");
            when(faction.getName(console)).thenReturn("\u00a7cTeam");
            field.set(null, manager);
            LegacyChatFactions factions = new LegacyChatFactions();

            ChatFaction result = factions.getPlayerFaction(player.asPlayer());
            assertEquals("\u00a7aTeam", result.name(recipient.asPlayer()));
            assertEquals("\u00a7cTeam", result.name(console));
            assertNull(factions.getPlayerFaction(player.asPlayer()));
            verify(manager, times(2)).getPlayerFaction(player.asPlayer());
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void profilesDelegateLazilyToUserdataSettingsAndIgnoring() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus plugin = mock(Lazarus.class);
            ProfilesApi api = mock(ProfilesApi.class);
            Userdata data = mock(Userdata.class);
            Settings settings = mock(Settings.class);
            TestChatPlayer player = new TestChatPlayer("Player");
            TestChatPlayer other = new TestChatPlayer("Other");
            when(plugin.getUserdataManager()).thenReturn(api);
            when(api.getUserdata(player.asPlayer())).thenReturn(data);
            when(data.getSettings()).thenReturn(settings);
            when(settings.isPublicChat()).thenReturn(true, false);
            when(data.isIgnoring(other.asPlayer())).thenReturn(true);
            field.set(null, plugin);
            LegacyChatProfiles profiles = new LegacyChatProfiles();

            ChatProfile profile = profiles.getProfile(player.asPlayer());
            assertTrue(profile.isPublicChat());
            assertEquals(false, profile.isPublicChat());
            assertTrue(profile.isIgnoring(other.asPlayer()));
            verify(api).getUserdata(player.asPlayer());
            verify(data).isIgnoring(other.asPlayer());

            when(api.getUserdata(other.asPlayer())).thenReturn(null);
            ChatProfile missing = profiles.getProfile(other.asPlayer());
            assertThrows(NullPointerException.class, missing::isPublicChat);
            assertThrows(NullPointerException.class, () -> missing.isIgnoring(player.asPlayer()));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void serverReturnsBukkitConsoleSenderAndBroadcastsSendToConsoleAndOnlinePlayers() {
        TestChatPlayer first = new TestChatPlayer("First");
        TestChatPlayer second = new TestChatPlayer("Second");
        try(TestChatBukkitServer server = TestChatBukkitServer.install()) {
            server.online.add(first.asPlayer());
            server.online.add(second.asPlayer());
            assertSame(server.console(), new LegacyChatServer().consoleSender());

            LegacyChatBroadcasts broadcasts = new LegacyChatBroadcasts();
            broadcasts.send("hello");
            assertEquals(Collections.singletonList("hello"), server.consoleMessages);
            assertEquals(Collections.singletonList("hello"), first.messages());
            assertEquals(Collections.singletonList("hello"), second.messages());

            broadcasts.send("");
            assertEquals(1, server.consoleMessages.size());
            assertEquals(1, first.messages().size());
        }
        new LegacyChatBroadcasts().send("");
    }

    @Test
    void timersAcquireCooldownTimerOncePerHandleAndDelegateMethods() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CooldownTimer timer = mock(CooldownTimer.class);
            TestChatPlayer player = new TestChatPlayer("Player");
            when(manager.getCooldownTimer()).thenReturn(timer);
            when(timer.isActive(player.asPlayer(), "LFF")).thenReturn(true);
            when(timer.getTimeLeft(player.asPlayer(), "LFF")).thenReturn("7.5");
            field.set(null, manager);
            LegacyChatTimers timers = new LegacyChatTimers();

            me.qiooip.lazarus.modules.chat.api.ChatCooldown handle = timers.cooldown();
            assertTrue(handle.isActive(player.asPlayer(), "LFF"));
            assertEquals("7.5", handle.getTimeLeft(player.asPlayer(), "LFF"));
            handle.activate(player.asPlayer(), "LFF", 5, "expired");

            verify(manager, times(1)).getCooldownTimer();
            verify(timer).isActive(player.asPlayer(), "LFF");
            verify(timer).getTimeLeft(player.asPlayer(), "LFF");
            verify(timer).activate(player.asPlayer(), "LFF", 5, "expired");
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void prefixAdaptersUseInjectedChatApiAndTranslateColors() {
        FakeChatApi api = new FakeChatApi();
        api.prefix = "&c[Rank] &7";
        TestChatPlayer player = new TestChatPlayer("Player");

        assertEquals("\u00a7c[Rank] \u00a77", new LegacyMessagingPrefix(api).prefix(player.asPlayer()));
        assertEquals("\u00a7c[Rank] \u00a77", new LegacyReclaimChatPrefix(api).rankPrefix(player.asPlayer()));
        assertEquals("\u00a7c[Rank] \u00a77", new LegacyDynamicChat(api).rankPrefix(player.asPlayer()));
        assertEquals(Arrays.asList(player.asPlayer(), player.asPlayer(), player.asPlayer()), api.prefixPlayers);

        assertThrows(NullPointerException.class, () -> new LegacyMessagingPrefix(null));
        assertThrows(NullPointerException.class, () -> new LegacyReclaimChatPrefix(null));
        assertThrows(NullPointerException.class, () -> new LegacyDynamicChat(null));
    }
}
