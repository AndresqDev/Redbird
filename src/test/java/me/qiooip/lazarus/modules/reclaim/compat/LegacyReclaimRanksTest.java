package me.qiooip.lazarus.modules.reclaim.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyReclaimRanks;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.reclaim.domain.ReclaimRank;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyReclaimRanksTest {

    @Test
    void loadsRanksInSectionOrderWithTranslatedNamesAndCommands() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(lazarus.getConfig()).thenReturn(config);
            when(config.getSection("RECLAIM_COMMAND")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("1", "2")));
            when(section.getString("1.RANK_NAME", "")).thenReturn("&5Supreme");
            when(section.getString("1.PERMISSION")).thenReturn("lazarus.reclaim.supreme");
            when(section.getStringList("1.COMMANDS")).thenReturn(Arrays.asList("cmd1", "cmd2"));
            when(section.getString("2.RANK_NAME", "")).thenReturn("&4Ruby");
            when(section.getString("2.PERMISSION")).thenReturn("lazarus.reclaim.ruby");
            when(section.getStringList("2.COMMANDS")).thenReturn(Arrays.asList("cmd3"));
            field.set(null, lazarus);

            List<ReclaimRank> ranks = new LegacyReclaimRanks().loadRanks();

            assertEquals(2, ranks.size());
            assertEquals("§5Supreme", ranks.get(0).name());
            assertEquals("lazarus.reclaim.supreme", ranks.get(0).permission());
            assertEquals(Arrays.asList("cmd1", "cmd2"), ranks.get(0).commands());
            assertEquals("§4Ruby", ranks.get(1).name());
            assertEquals("lazarus.reclaim.ruby", ranks.get(1).permission());
            assertEquals(Arrays.asList("cmd3"), ranks.get(1).commands());
        } finally {
            field.set(null, old);
        }
    }
}
