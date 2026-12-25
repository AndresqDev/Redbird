package me.qiooip.lazarus.modules.mobstack.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMobStackLoggers;
import me.qiooip.lazarus.compat.lazarus.LegacyMobStackSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyMobStackWorlds;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.mobstack.support.TestBukkitServer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyMobStackAdaptersTest {

    @Test
    void settingsReadLiveConfig() {
        boolean oldEnabled = Config.MOB_STACK_ENABLED;
        String oldColor = Config.MOB_STACK_COLOR;
        int oldRadius = Config.MOB_STACK_RADIUS;
        List<String> oldEntities = Config.MOB_STACK_ENTITIES;
        int oldMax = Config.MOB_STACK_MAX_AMOUNT;
        try {
            Config.MOB_STACK_ENABLED = false;
            Config.MOB_STACK_COLOR = "GREEN";
            Config.MOB_STACK_RADIUS = 7;
            Config.MOB_STACK_ENTITIES = Arrays.asList("COW", "PIG");
            Config.MOB_STACK_MAX_AMOUNT = 50;
            LegacyMobStackSettings settings = new LegacyMobStackSettings();
            assertFalse(settings.enabled());
            assertEquals("GREEN", settings.colorName());
            assertEquals(7, settings.radius());
            assertEquals(Arrays.asList("COW", "PIG"), settings.entities());
            assertEquals(50, settings.maxAmount());
            Config.MOB_STACK_ENABLED = true;
            assertTrue(settings.enabled());
        } finally {
            Config.MOB_STACK_ENABLED = oldEnabled;
            Config.MOB_STACK_COLOR = oldColor;
            Config.MOB_STACK_RADIUS = oldRadius;
            Config.MOB_STACK_ENTITIES = oldEntities;
            Config.MOB_STACK_MAX_AMOUNT = oldMax;
        }
    }

    @Test
    void loggersDelegateToNmsUtils() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            Entity logger = mock(Entity.class);
            Entity normal = mock(Entity.class);
            when(nms.isCombatLogger(logger)).thenReturn(true);
            when(nms.isCombatLogger(normal)).thenReturn(false);
            field.set(null, nms);
            LegacyMobStackLoggers loggers = new LegacyMobStackLoggers();
            assertTrue(loggers.isCombatLogger(logger));
            assertFalse(loggers.isCombatLogger(normal));
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void worldsDelegateToBukkitWorlds() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            World first = mock(World.class);
            World second = mock(World.class);
            when(server.server().getWorlds()).thenReturn(Arrays.asList(first, second));
            LegacyMobStackWorlds worlds = new LegacyMobStackWorlds();
            assertEquals(Arrays.asList(first, second), worlds.worlds());
        }
    }
}
