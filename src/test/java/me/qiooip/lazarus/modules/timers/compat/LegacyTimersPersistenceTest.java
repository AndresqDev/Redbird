package me.qiooip.lazarus.modules.timers.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersFile;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersPersistence;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersSection;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.modules.timers.TimersModule;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersSection;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import org.bukkit.configuration.ConfigurationSection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTimersPersistenceTest {

    @Test
    void fileAndSectionAdaptersDelegateToConfigFile() {
        ConfigFile configFile = mock(ConfigFile.class);
        ConfigurationSection section = mock(ConfigurationSection.class);
        when(configFile.getSection("PvpProtTimer")).thenReturn(section);
        when(section.getKeys(false)).thenReturn(new LinkedHashSet<>(Arrays.asList("a", "b")));
        when(section.getLong("a")).thenReturn(5L);
        when(configFile.createSection("NewSection")).thenReturn(section);
        when(configFile.getInt("SaleTimer")).thenReturn(42);

        LegacyTimersFile file = new LegacyTimersFile(configFile);
        assertEquals(configFile, file.configFile());

        TimersSection wrapped = file.section("PvpProtTimer");
        assertNotNull(wrapped);
        assertEquals(Arrays.asList("a", "b"), wrapped.keys());
        assertEquals(5L, wrapped.getLong("a"));
        wrapped.set("a", 7L);
        verify(section).set("a", 7L);

        assertNull(file.section("Missing"));
        TimersSection created = file.createSection("NewSection");
        assertEquals(Arrays.asList("a", "b"), created.keys());
        assertEquals(42, file.getInt("SaleTimer"));
        file.set("SaleTimer", null);
        verify(configFile).set("SaleTimer", null);
        file.save();
        verify(configFile).save();
    }

    @Test
    void legacyPersistenceRoundTripsYamlWithModule(@TempDir Path tempDir) throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            Field dataFolder = org.bukkit.plugin.java.JavaPlugin.class.getDeclaredField("dataFolder");
            dataFolder.setAccessible(true);
            dataFolder.set(plugin, tempDir.toFile());
            doAnswer(invocation -> {
                String resource = invocation.getArgument(0);
                try(InputStream stream = LegacyTimersPersistenceTest.class.getClassLoader()
                    .getResourceAsStream(resource)) {
                    if(stream != null) {
                        Files.copy(stream, tempDir.resolve(resource), StandardCopyOption.REPLACE_EXISTING);
                    }
                }
                return null;
            }).when(plugin).saveResource(anyString(), anyBoolean());
            setStatic(Lazarus.class, "instance", plugin);

            LegacyTimersPersistence persistence = new LegacyTimersPersistence();
            TimersFile initial = persistence.file();
            assertTrue(Files.exists(tempDir.resolve("timers.yml")));
            assertEquals("PvpProtTimer", initial.section("PvpProtTimer") != null
                ? "PvpProtTimer" : "missing");
            initial.set("SaleTimer", 3600L);
            initial.save();

            TimersTestFixture fixture = new TimersTestFixture();
            TimersModule module = new TimersModule(
                fixture.settings, fixture.messages, persistence, () -> fixture.executor,
                fixture.scheduler, fixture.events, fixture.players, fixture.factions,
                fixture.claims, fixture.glass, fixture.teleport, fixture.scoreboard,
                fixture.games, fixture.logout, fixture.broadcasts, fixture.formatting, fixture.log);
            module.start();

            assertTrue(module.service().saleTimer().isActive());
            fixture.executor.advance(1000);
            UUID playerId = UUID.randomUUID();
            org.bukkit.entity.Player player = TimersTestFixture.player(playerId);
            module.service().appleTimer().activate(player, 30);
            module.stop();

            ConfigFile saved = new ConfigFile("timers.yml");
            assertEquals(3599, saved.getInt("SaleTimer"));
            ConfigurationSection appleSection = saved.getConfigurationSection("AppleTimer");
            assertNotNull(appleSection);
            assertEquals(30000L, appleSection.getLong(playerId.toString()));
            assertNotNull(saved.getConfigurationSection("PvpProtTimer"));
            assertNotNull(saved.getConfigurationSection("GAppleTimer"));
            assertEquals(1, module.service().persistence().file().section("AppleTimer").keys().size());

            persistence.reset();
            assertTrue(persistence.configFile().getFile().exists());
            assertTrue(persistence.configFile().getConfigurationSection("SaleTimer").getKeys(false).isEmpty());
            assertTrue(persistence.configFile().getConfigurationSection("AppleTimer").getKeys(false).isEmpty());
            assertNotNull(persistence.configFile().getConfigurationSection("PvpProtTimer"));
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    private static Object getStatic(Class<?> type, String fieldName) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setStatic(Class<?> type, String fieldName, Object value) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }
}
