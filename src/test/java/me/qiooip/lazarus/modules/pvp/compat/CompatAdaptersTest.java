package me.qiooip.lazarus.modules.pvp.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpClock;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpConfigFiles;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpFaction;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpRandom;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpScoreboard;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyPvpTypes;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.pvp.api.AbilityType;
import me.qiooip.lazarus.scoreboard.PlayerScoreboard;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CompatAdaptersTest {

    @Test
    void clockAndRandomAndTypeMappingsDelegateDirectly() {
        long before = System.currentTimeMillis();
        long now = new LegacyPvpClock().currentTimeMillis();
        long after = System.currentTimeMillis();
        assertTrue(now >= before && now <= after);

        int first = new LegacyPvpRandom().nextInt();
        int second = new LegacyPvpRandom().nextInt();
        assertTrue(first != second || first == Integer.MIN_VALUE);

        assertEquals(me.qiooip.lazarus.abilities.AbilityType.AGGRESSIVE_PEARL,
            LegacyPvpTypes.abilityType(AbilityType.AGGRESSIVE_PEARL));
        assertEquals(me.qiooip.lazarus.classes.manager.PvpClassType.ARCHER,
            LegacyPvpTypes.pvpClassType("Archer"));
    }

    @Test
    void settingsReadLiveConfigFieldsAndLimits() {
        int oldWarmup = Config.ARCHER_WARMUP;
        boolean oldBardTag = Config.BARD_COMBAT_TAG_ON_CLICKABLE_ITEM;
        Map<String, Integer> oldLimits = Config.FACTION_PVP_CLASS_LIMIT;
        try {
            Config.ARCHER_WARMUP = 7;
            Config.BARD_COMBAT_TAG_ON_CLICKABLE_ITEM = true;
            Map<String, Integer> limits = new HashMap<>();
            limits.put("Archer", 3);
            Config.FACTION_PVP_CLASS_LIMIT = limits;
            LegacyPvpSettings settings = new LegacyPvpSettings();
            assertEquals(7, settings.archerWarmup());
            assertTrue(settings.bardCombatTagOnClickableItem());
            assertEquals(Integer.valueOf(3), settings.factionPvpClassLimit("Archer"));
            assertEquals(null, settings.factionPvpClassLimit("Missing"));
        } finally {
            Config.ARCHER_WARMUP = oldWarmup;
            Config.BARD_COMBAT_TAG_ON_CLICKABLE_ITEM = oldBardTag;
            Config.FACTION_PVP_CLASS_LIMIT = oldLimits;
        }
    }

    @Test
    void messagesAndConfigFilesDelegateToLazarusFiles() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object previous = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile language = mock(ConfigFile.class);
            ConfigFile abilities = mock(ConfigFile.class);
            ConfigFile classes = mock(ConfigFile.class);
            when(lazarus.getLanguage()).thenReturn(language);
            when(lazarus.getAbilitiesFile()).thenReturn(abilities);
            when(lazarus.getClassesFile()).thenReturn(classes);
            when(language.getString("PREFIX")).thenReturn("P");
            when(language.getStringList("ABILITIES.FOO")).thenReturn(Arrays.asList("a", "b"));
            when(language.getString("MISSING")).thenReturn("");
            field.set(null, lazarus);

            LegacyPvpMessages messages = new LegacyPvpMessages();
            assertEquals("P", messages.text("PREFIX"));
            assertEquals(Arrays.asList("a", "b"), messages.lines("ABILITIES.FOO"));
            assertTrue(messages.text("MISSING").isEmpty());

            LegacyPvpConfigFiles configFiles = new LegacyPvpConfigFiles();
            assertSame(abilities, configFiles.abilities());
            assertSame(classes, configFiles.classes());
        } finally {
            field.set(null, previous);
        }
    }

    @Test
    void factionAdapterPreservesIdentityOnlinePlayersAndAllyChecks() {
        UUID id = UUID.randomUUID();
        PlayerFaction faction = mock(PlayerFaction.class);
        Player online = mock(Player.class);
        PlayerFaction allyRaw = mock(PlayerFaction.class);
        when(allyRaw.getId()).thenReturn(UUID.randomUUID());
        when(faction.getId()).thenReturn(id);
        when(faction.getOnlinePlayers()).thenReturn(Arrays.asList(online));
        when(faction.isAlly(allyRaw)).thenReturn(true);

        LegacyPvpFaction wrapper = new LegacyPvpFaction(faction);
        LegacyPvpFaction ally = new LegacyPvpFaction(allyRaw);
        assertEquals(id, wrapper.id());
        assertEquals(Arrays.asList(online), wrapper.onlinePlayers());
        assertSame(faction, wrapper.faction());
        assertTrue(wrapper.isAlly(ally));
        assertFalse(wrapper.isAlly(null));
        assertEquals(wrapper, new LegacyPvpFaction(faction));
        assertEquals(wrapper.hashCode(), id.hashCode());
        assertFalse(wrapper.equals("other"));
    }

    @Test
    void scoreboardAdapterForwardsLinesAndPlaceholders() {
        PlayerScoreboard scoreboard = mock(PlayerScoreboard.class);
        LegacyPvpScoreboard adapter = new LegacyPvpScoreboard(scoreboard);
        adapter.addLine(ChatColor.BLUE);
        adapter.add("placeholder", "value");
        verify(scoreboard).addLine(ChatColor.BLUE);
        verify(scoreboard).add("placeholder", "value");
    }
}
