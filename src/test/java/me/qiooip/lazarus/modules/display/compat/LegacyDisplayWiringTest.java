package me.qiooip.lazarus.modules.display.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayWiring;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.display.ScoreboardModule;
import me.qiooip.lazarus.modules.display.TabModule;
import me.qiooip.lazarus.modules.display.support.TestDisplayBukkitServer;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.tab.TabManager;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyDisplayWiringTest {

    private static Object getStatic(Class<?> type, String field) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        return target.get(null);
    }

    private static void setStatic(Class<?> type, String field, Object value) throws Exception {
        Field target = type.getDeclaredField(field);
        target.setAccessible(true);
        target.set(null, value);
    }

    @Test
    void wiringBuildsScoreboardAndTabModulesAndLegacyUpdaterWrappers() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        String oldConquest = Config.CONQUEST_FACTION_FORMAT;
        String oldKoth = Config.KOTH_PLACEHOLDER;
        String oldFocus = Config.FACTION_FOCUS_TITLE_PLACEHOLDER;
        try(TestDisplayBukkitServer bukkit = TestDisplayBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile tabFile = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(plugin.getTabFile()).thenReturn(tabFile);
            when(tabFile.getSection(anyString())).thenReturn(section);
            when(tabFile.getStringList(anyString())).thenReturn(Collections.emptyList());
            when(section.getBoolean(anyString())).thenReturn(true);
            when(section.getInt(anyString())).thenReturn(0);
            when(section.getString(anyString())).thenReturn("§x");
            when(section.getStringList(anyString())).thenReturn(Collections.emptyList());
            when(section.getStringList("IN_FACTION")).thenReturn(Arrays.asList("a", "b"));
            when(section.getStringList("NO_FACTION")).thenReturn(Arrays.asList("a", "b"));
            Config.CONQUEST_FACTION_FORMAT = "";
            Config.KOTH_PLACEHOLDER = "";
            Config.FACTION_FOCUS_TITLE_PLACEHOLDER = "";
            setStatic(Lazarus.class, "instance", plugin);

            ScoreboardModule scoreboard = LegacyDisplayWiring.createScoreboardModule(plugin);
            TabModule tab = LegacyDisplayWiring.createTabModule(plugin);

            assertEquals("scoreboard", scoreboard.name());
            assertEquals("tab", tab.name());
            assertNotNull(scoreboard.service());
            assertNotNull(tab.service());
            assertNotNull(LegacyDisplayWiring.createScoreboardUpdater(mock(ScoreboardManager.class)));
            assertNotNull(LegacyDisplayWiring.createTabUpdater(mock(TabManager.class)));
            assertEquals(4, bukkit.delayedTasks.size());
        } finally {
            Config.CONQUEST_FACTION_FORMAT = oldConquest;
            Config.KOTH_PLACEHOLDER = oldKoth;
            Config.FACTION_FOCUS_TITLE_PLACEHOLDER = oldFocus;
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }
}
