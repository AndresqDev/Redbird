package me.qiooip.lazarus.modules.rankrevive.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveRanks;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.rankrevive.domain.RankReviveRank;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyRankReviveRanksTest {

    @Test
    void loadsRanksInSectionOrderWithTranslatedNamesAndCooldowns() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(lazarus.getConfig()).thenReturn(config);
            when(config.getSection("RANK_REVIVE_COMMAND")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("1", "2")));
            when(section.getString("1.RANK_NAME", "")).thenReturn("&4Ruby");
            when(section.getString("1.PERMISSION")).thenReturn("lazarus.rankrevive.ruby");
            when(section.getInt("1.COOLDOWN")).thenReturn(30);
            when(section.getString("2.RANK_NAME", "")).thenReturn("&5Supreme");
            when(section.getString("2.PERMISSION")).thenReturn("lazarus.rankrevive.supreme");
            when(section.getInt("2.COOLDOWN")).thenReturn(60);
            field.set(null, lazarus);

            List<RankReviveRank> ranks = new LegacyRankReviveRanks().loadRanks();

            assertEquals(2, ranks.size());
            assertEquals("§4Ruby", ranks.get(0).name());
            assertEquals("lazarus.rankrevive.ruby", ranks.get(0).permission());
            assertEquals(30, ranks.get(0).cooldown());
            assertEquals("§5Supreme", ranks.get(1).name());
            assertEquals("lazarus.rankrevive.supreme", ranks.get(1).permission());
            assertEquals(60, ranks.get(1).cooldown());
        } finally {
            field.set(null, old);
        }
    }
}
