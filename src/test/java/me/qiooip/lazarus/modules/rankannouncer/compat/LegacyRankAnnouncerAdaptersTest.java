package me.qiooip.lazarus.modules.rankannouncer.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncements;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyRankAnnouncerSettings;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncement;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerTask;
import me.qiooip.lazarus.modules.rankannouncer.support.TestBukkitServer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRankAnnouncerAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldEnabled = Config.ONLINE_RANK_ANNOUNCER_ENABLED;
        int oldInterval = Config.ONLINE_RANK_ANNOUNCER_INTERVAL;
        try {
            Config.ONLINE_RANK_ANNOUNCER_ENABLED = false;
            Config.ONLINE_RANK_ANNOUNCER_INTERVAL = 42;
            LegacyRankAnnouncerSettings settings = new LegacyRankAnnouncerSettings();
            assertFalse(settings.enabled());
            assertEquals(42, settings.intervalSeconds());
            Config.ONLINE_RANK_ANNOUNCER_ENABLED = true;
            assertTrue(settings.enabled());
        } finally {
            Config.ONLINE_RANK_ANNOUNCER_ENABLED = oldEnabled;
            Config.ONLINE_RANK_ANNOUNCER_INTERVAL = oldInterval;
        }
    }

    @Test
    void announcementsReadSectionKeysPermissionsAndTranslatedPrefixes() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            Set<String> keys = new LinkedHashSet<>(Arrays.asList("1", "2"));
            when(lazarus.getConfig()).thenReturn(config);
            when(config.getSection("ONLINE_RANK_ANNOUNCER")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(keys);
            when(section.getString(any())).thenAnswer(invocation -> {
                String path = invocation.getArgument(0);
                if(path.equals("1.PERMISSION")) return "lazarus.rank.announce.supreme";
                if(path.equals("1.RANK_PREFIX")) return "&8(&5Supreme&8) &d";
                if(path.equals("2.PERMISSION")) return "lazarus.rank.announce.ruby";
                if(path.equals("2.RANK_PREFIX")) return "&8(&4Ruby&8) &c";
                return null;
            });
            field.set(null, lazarus);
            List<RankAnnouncement> list = new LegacyRankAnnouncements().load();
            assertEquals(2, list.size());
            assertEquals("lazarus.rank.announce.supreme", list.get(0).permission());
            assertEquals("§8(§5Supreme§8) §d", list.get(0).rankPrefix());
            assertEquals("lazarus.rank.announce.ruby", list.get(1).permission());
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void messagesReadLiveLanguage() {
        String oldDelimiter = Language.ONLINE_RANK_ANNOUNCER_DELIMITER;
        List<String> oldMessage = Language.ONLINE_RANK_ANNOUNCER_MESSAGE;
        try {
            Language.ONLINE_RANK_ANNOUNCER_DELIMITER = "DEL";
            Language.ONLINE_RANK_ANNOUNCER_MESSAGE = Arrays.asList("a", "b");
            LegacyRankAnnouncerMessages messages = new LegacyRankAnnouncerMessages();
            assertEquals("DEL", messages.delimiter());
            assertEquals(Arrays.asList("a", "b"), messages.lines());
            Language.ONLINE_RANK_ANNOUNCER_DELIMITER = "CHANGED";
            assertEquals("CHANGED", messages.delimiter());
        } finally {
            Language.ONLINE_RANK_ANNOUNCER_DELIMITER = oldDelimiter;
            Language.ONLINE_RANK_ANNOUNCER_MESSAGE = oldMessage;
        }
    }

    @Test
    void schedulerSchedulesLaterAndAsyncTimerAndCancelsTasks() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            BukkitTask laterTask = mock(BukkitTask.class);
            BukkitTask timerTask = mock(BukkitTask.class);
            Runnable laterAction = mock(Runnable.class);
            Runnable timerAction = mock(Runnable.class);
            when(server.scheduler().runTaskLater(eq(plugin), any(Runnable.class), eq(10L)))
                .thenReturn(laterTask);
            when(server.scheduler().runTaskTimerAsynchronously(eq(plugin), any(Runnable.class),
                eq(0L), eq(40L))).thenReturn(timerTask);
            LegacyRankAnnouncerScheduler scheduler = new LegacyRankAnnouncerScheduler();

            RankAnnouncerTask later = scheduler.scheduleLater(10L, laterAction);
            RankAnnouncerTask timer = scheduler.scheduleAsyncTimer(0L, 40L, timerAction);

            ArgumentCaptor<Runnable> laterCaptor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTaskLater(eq(plugin), laterCaptor.capture(), eq(10L));
            laterCaptor.getValue().run();
            verify(laterAction).run();
            ArgumentCaptor<Runnable> timerCaptor = ArgumentCaptor.forClass(Runnable.class);
            verify(server.scheduler()).runTaskTimerAsynchronously(eq(plugin),
                timerCaptor.capture(), eq(0L), eq(40L));
            timerCaptor.getValue().run();
            verify(timerAction).run();
            later.cancel();
            timer.cancel();
            verify(laterTask).cancel();
            verify(timerTask).cancel();
        } finally {
            field.set(null, old);
        }
    }
}
