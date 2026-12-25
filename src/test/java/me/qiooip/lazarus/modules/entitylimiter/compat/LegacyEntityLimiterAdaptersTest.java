package me.qiooip.lazarus.modules.entitylimiter.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyEntityLimiterSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyEntityLimits;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.ConfigFile;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyEntityLimiterAdaptersTest {

    @Test
    void limitsReadDisabledEntityKeysFromLimitersFile() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            Lazarus lazarus = mock(Lazarus.class);
            ConfigFile file = mock(ConfigFile.class);
            ConfigurationSection section = mock(ConfigurationSection.class);
            Set<String> keys = new LinkedHashSet<>(Arrays.asList("CHICKEN", "COW", "BOAT"));
            when(lazarus.getLimitersFile()).thenReturn(file);
            when(file.getSection("ENTITY_LIMITER")).thenReturn(section);
            when(section.getKeys(false)).thenReturn(keys);
            when(section.getBoolean(anyString())).thenAnswer(invocation ->
                !invocation.<String>getArgument(0).equals("CHICKEN"));
            field.set(null, lazarus);

            Set<EntityType> disabled = new LegacyEntityLimits().load();

            assertEquals(1, disabled.size());
            assertTrue(disabled.contains(EntityType.CHICKEN));
            assertFalse(disabled.contains(EntityType.COW));
            assertFalse(disabled.contains(EntityType.BOAT));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void settingsReadLiveConfigAndAllowedReasons() {
        boolean oldOnly = Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS;
        int oldLimit = Config.MOB_LIMIT_PER_CHUNK;
        try {
            Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS = true;
            Config.MOB_LIMIT_PER_CHUNK = 17;
            LegacyEntityLimiterSettings settings = new LegacyEntityLimiterSettings();

            assertTrue(settings.mobsSpawnOnlyFromSpawners());
            assertEquals(17, settings.mobLimitPerChunk());
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.SPAWNER));
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.EGG));
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.SPAWNER_EGG));
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.BREEDING));
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.CUSTOM));
            assertTrue(settings.isAllowedSpawnReason(SpawnReason.SLIME_SPLIT));
            assertFalse(settings.isAllowedSpawnReason(SpawnReason.NATURAL));
            assertFalse(settings.isAllowedSpawnReason(SpawnReason.JOCKEY));
            Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS = false;
            assertFalse(settings.mobsSpawnOnlyFromSpawners());
        } finally {
            Config.MOBS_SPAWN_ONLY_FROM_SPAWNERS = oldOnly;
            Config.MOB_LIMIT_PER_CHUNK = oldLimit;
        }
    }
}
