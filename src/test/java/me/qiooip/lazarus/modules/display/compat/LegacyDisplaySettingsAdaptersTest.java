package me.qiooip.lazarus.modules.display.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDisplayScoreboardMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyDisplayScoreboardSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyTabConfig;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.config.Language;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyDisplaySettingsAdaptersTest {

    @Test
    void scoreboardSettingsReadAllConfigFieldsLiveAndMapCorrectly() throws Exception {
        String[][] mapping = {
            { "title", "SCOREBOARD_TITLE" },
            { "lineColor", "SCOREBOARD_LINE_COLOR" },
            { "lineInvisible", "SCOREBOARD_LINE_INVISIBLE" },
            { "lineAfterEverySection", "SCOREBOARD_LINE_AFTER_EVERY_SECTION" },
            { "footerEnabled", "SCOREBOARD_FOOTER_ENABLED" },
            { "footerPlaceholder", "SCOREBOARD_FOOTER_PLACEHOLDER" },
            { "teammateColor", "TEAMMATE_COLOR" },
            { "allyColor", "ALLY_COLOR" },
            { "enemyColor", "ENEMY_COLOR" },
            { "archerTaggedColor", "ARCHER_TAGGED_COLOR" },
            { "focusedColor", "FOCUSED_COLOR" },
            { "sotwColor", "SOTW_COLOR" },
            { "staffModeColor", "STAFF_MODE_COLOR" },
            { "claimPlaceholder", "CLAIM_PLACEHOLDER" },
            { "kitmapModeEnabled", "KITMAP_MODE_ENABLED" },
            { "kitmapStatsTitlePlaceholder", "KITMAP_STATS_TITLE_PLACEHOLDER" },
            { "kitmapStatsKillsPlaceholder", "KITMAP_STATS_KILLS_PLACEHOLDER" },
            { "kitmapStatsDeathsPlaceholder", "KITMAP_STATS_DEATHS_PLACEHOLDER" },
            { "kitmapStatsBalancePlaceholder", "KITMAP_STATS_BALANCE_PLACEHOLDER" },
            { "kitmapStatsKillstreakPlaceholder", "KITMAP_STATS_KILLSTREAK_PLACEHOLDER" },
            { "rebootPlaceholder", "REBOOT_PLACEHOLDER" },
            { "conquestPlaceholder", "CONQUEST_PLACEHOLDER" },
            { "conquestFactionFormat", "CONQUEST_FACTION_FORMAT" },
            { "kothPlaceholder", "KOTH_PLACEHOLDER" },
            { "dtcPlaceholder", "DTC_PLACEHOLDER" },
            { "enderDragonPlaceholder", "ENDER_DRAGON_PLACEHOLDER" },
            { "factionFocusTitlePlaceholder", "FACTION_FOCUS_TITLE_PLACEHOLDER" },
            { "factionFocusDtrPlaceholder", "FACTION_FOCUS_DTR_PLACEHOLDER" },
            { "factionFocusHqPlaceholder", "FACTION_FOCUS_HQ_PLACEHOLDER" },
            { "factionFocusOnlinePlaceholder", "FACTION_FOCUS_ONLINE_PLACEHOLDER" },
            { "factionRallyTitlePlaceholder", "FACTION_RALLY_TITLE_PLACEHOLDER" },
            { "factionRallyWorldPlaceholder", "FACTION_RALLY_WORLD_PLACEHOLDER" },
            { "factionRallyLocationPlaceholder", "FACTION_RALLY_LOCATION_PLACEHOLDER" },
            { "factionRallyIncludeYCoordinate", "FACTION_RALLY_INCLUDE_Y_COORDINATE" },
            { "staffModePlaceholder", "STAFFMODE_PLACEHOLDER" },
            { "vanishPlaceholder", "VANISH_PLACEHOLDER" },
            { "visibilityPlaceholder", "VISIBILITY_PLACEHOLDER" },
            { "chatModePlaceholder", "CHATMODE_PLACEHOLDER" },
            { "gameModePlaceholder", "GAMEMODE_PLACEHOLDER" },
            { "onlinePlaceholder", "ONLINE_PLACEHOLDER" },
            { "staffSbVanished", "STAFF_SB_VANISHED" },
            { "staffSbVisible", "STAFF_SB_VISIBLE" },
            { "staffSbStaffChat", "STAFF_SB_STAFFCHAT" },
            { "staffSbGlobal", "STAFF_SB_GLOBAL" },
            { "staffSbSurvival", "STAFF_SB_SURVIVAL" },
            { "staffSbCreative", "STAFF_SB_CREATIVE" },
            { "abilitiesTitlePlaceholder", "ABILITIES_TITLE_PLACEHOLDER" },
            { "abilitiesGlobalCooldownPlaceholder", "ABILITIES_GLOBAL_COOLDOWN_PLACEHOLDER" },
            { "kingTitlePlaceholder", "KING_TITLE_PLACEHOLDER" },
            { "kingKingPlaceholder", "KING_KING_PLACEHOLDER" },
            { "kingTimeLastedPlaceholder", "KING_TIME_LASTED_PLACEHOLDER" },
            { "kingWorldPlaceholder", "KING_WORLD_PLACEHOLDER" },
            { "kingLocationPlaceholder", "KING_LOCATION_PLACEHOLDER" },
            { "lunarEnabled", "LUNAR_CLIENT_API_ENABLED" },
            { "lunarNametagsEnabled", "LUNAR_CLIENT_API_NAMETAGS_ENABLED" },
            { "lunarNametagsFaction", "LUNAR_CLIENT_API_NAMETAGS_FACTION" }
        };

        Map<Field, Object> oldValues = new HashMap<>();
        LegacyDisplayScoreboardSettings adapter = new LegacyDisplayScoreboardSettings();
        try {
            for(String[] entry : mapping) {
                Method method = LegacyDisplayScoreboardSettings.class.getMethod(entry[0]);
                Field field = Config.class.getField(entry[1]);
                oldValues.put(field, field.get(null));

                if(method.getReturnType() == boolean.class) {
                    field.setBoolean(null, true);
                    assertEquals(true, method.invoke(adapter), entry[0]);
                    field.setBoolean(null, false);
                    assertEquals(false, method.invoke(adapter), entry[0]);
                } else {
                    String value = "value-" + entry[1];
                    field.set(null, value);
                    assertEquals(value, method.invoke(adapter), entry[0]);
                    field.set(null, value + "-2");
                    assertEquals(value + "-2", method.invoke(adapter), entry[0]);
                }
            }
        } finally {
            for(Map.Entry<Field, Object> entry : oldValues.entrySet()) {
                entry.getKey().set(null, entry.getValue());
            }
        }
    }

    @Test
    void linePrefixIsCapturedOnceLikeLegacyStaticFinalLine() {
        String old = Config.SCOREBOARD_LINE_COLOR;
        try {
            Config.SCOREBOARD_LINE_COLOR = "§9";
            LegacyDisplayScoreboardSettings first = new LegacyDisplayScoreboardSettings();
            assertEquals("§9§m------", first.linePrefix());

            Config.SCOREBOARD_LINE_COLOR = "§a";
            LegacyDisplayScoreboardSettings second = new LegacyDisplayScoreboardSettings();
            assertEquals("§a", second.lineColor());
            assertEquals("§9§m------", second.linePrefix());
        } finally {
            Config.SCOREBOARD_LINE_COLOR = old;
        }
    }

    @Test
    void scoreboardMessagesPrefixAndReadLanguageLive() {
        String oldPrefix = Language.PREFIX;
        String oldEnabled = Language.STAFF_SCOREBOARD_ENABLED;
        String oldDisabled = Language.STAFF_SCOREBOARD_DISABLED;
        try {
            Language.PREFIX = "P:";
            Language.STAFF_SCOREBOARD_ENABLED = "EN";
            Language.STAFF_SCOREBOARD_DISABLED = "DIS";
            LegacyDisplayScoreboardMessages messages = new LegacyDisplayScoreboardMessages();

            assertEquals("P:EN", messages.staffScoreboardEnabled());
            assertEquals("P:DIS", messages.staffScoreboardDisabled());

            Language.PREFIX = "Q:";
            Language.STAFF_SCOREBOARD_ENABLED = "EN2";
            Language.STAFF_SCOREBOARD_DISABLED = "DIS2";
            assertEquals("Q:EN2", messages.staffScoreboardEnabled());
            assertEquals("Q:DIS2", messages.staffScoreboardDisabled());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.STAFF_SCOREBOARD_ENABLED = oldEnabled;
            Language.STAFF_SCOREBOARD_DISABLED = oldDisabled;
        }
    }

    @Test
    void tabConfigDelegatesRootTranslatedAndSectionRawMethods() {
        ConfigFile file = mock(ConfigFile.class);
        ConfigurationSection section = mock(ConfigurationSection.class);
        List<String> root = Arrays.asList("§aone", "two");
        List<String> raw = Arrays.asList("&bone", "&btwo");
        when(file.getStringList("LEFT")).thenReturn(root);
        when(file.getSection("MODULE")).thenReturn(section);
        when(section.getBoolean("ENABLED")).thenReturn(true);
        when(section.getInt("START_SLOT")).thenReturn(7);
        when(section.getString("NAME")).thenReturn("&cName");
        when(section.getStringList("LINES")).thenReturn(raw);
        when(section.getStringList("MISSING")).thenReturn(Collections.emptyList());
        LegacyTabConfig config = new LegacyTabConfig(file);

        assertSame(root, config.list("LEFT"));
        assertEquals(Collections.emptyList(), config.list("MISSING"));

        TabConfigAccess access = new TabConfigAccess(config.section("MODULE"));
        assertTrue(access.enabled());
        assertEquals(7, access.startSlot());
        assertEquals("&cName", access.name());
        assertSame(raw, access.lines());
        assertFalse(access.missingBoolean());
        assertEquals(0, access.missingInt());
        assertEquals(null, access.missingString());
        assertEquals(Collections.emptyList(), access.missingList());
    }

    private static final class TabConfigAccess {

        private final me.qiooip.lazarus.modules.display.api.TabConfig.Section section;

        private TabConfigAccess(me.qiooip.lazarus.modules.display.api.TabConfig.Section section) {
            this.section = section;
        }

        private boolean enabled() {
            return this.section.getBoolean("ENABLED");
        }

        private int startSlot() {
            return this.section.getInt("START_SLOT");
        }

        private String name() {
            return this.section.getString("NAME");
        }

        private List<String> lines() {
            return this.section.getStringList("LINES");
        }

        private boolean missingBoolean() {
            return this.section.getBoolean("MISSING");
        }

        private int missingInt() {
            return this.section.getInt("MISSING");
        }

        private String missingString() {
            return this.section.getString("MISSING");
        }

        private List<String> missingList() {
            return this.section.getStringList("MISSING");
        }
    }
}
