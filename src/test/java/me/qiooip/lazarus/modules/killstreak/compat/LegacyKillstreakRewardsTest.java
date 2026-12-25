package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakRewards;
import me.qiooip.lazarus.config.ConfigFile;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyKillstreakRewardsTest {

    @Test
    void loadsIntegerKeysAndSkipsNonIntegerKeys() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile config = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            when(lazarus.getConfig()).thenReturn(config);
            when(config.getSection("KITMAP_KILLSTREAK.KILLS")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(
                Arrays.asList("3", "bad", "5")));
            when(section.getStringList("3")).thenReturn(Arrays.asList("give <player> 1", "econ <player>"));
            when(section.getStringList("5")).thenReturn(Arrays.asList("give <player> 2"));
            field.set(null, lazarus);

            Map<Integer, List<String>> rewards = new LegacyKillstreakRewards().load();

            assertEquals(2, rewards.size());
            assertEquals(Arrays.asList("give <player> 1", "econ <player>"), rewards.get(3));
            assertEquals(Arrays.asList("give <player> 2"), rewards.get(5));
        } finally {
            field.set(null, old);
        }
    }
}
