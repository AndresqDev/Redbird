package me.qiooip.lazarus.modules.lunarclient;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyLunarWiring;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.modules.lunarclient.support.TestBukkitServer;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LunarFacadeTest {

    @Test
    void wiringIfEnabledHonorsConfigAndPluginNameAndDoesNotStartModule() throws Exception {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Field instance = Lazarus.class.getDeclaredField("instance");
            instance.setAccessible(true);
            Object oldInstance = instance.get(null);
            boolean oldEnabled = Config.LUNAR_CLIENT_API_ENABLED;
            try {
                Lazarus plugin = mock(Lazarus.class);
                instance.set(null, plugin);
                Plugin bukkitPlugin = mock(Plugin.class);
                when(bukkit.pluginManager().isPluginEnabled("LunarClient-API")).thenReturn(false);

                Config.LUNAR_CLIENT_API_ENABLED = false;
                assertNull(LegacyLunarWiring.createModuleIfEnabled(bukkitPlugin));

                Config.LUNAR_CLIENT_API_ENABLED = true;
                assertNull(LegacyLunarWiring.createModuleIfEnabled(bukkitPlugin));

                when(bukkit.pluginManager().isPluginEnabled("LunarClient-API")).thenReturn(true);
                LunarModule module = LegacyLunarWiring.createModuleIfEnabled(plugin);
                assertNotNull(module);
                assertEquals("lunarclient", module.name());
                assertTrue(bukkit.listeners().isEmpty());
            } finally {
                Config.LUNAR_CLIENT_API_ENABLED = oldEnabled;
                instance.set(null, oldInstance);
            }
        }
    }

    @Test
    void cooldownTypeKeepsItsFrozenSurface() {
        assertEquals(Arrays.asList("APPLE", "COMBAT_TAG", "ENDERPEARL", "HOME", "LOGOUT", "STUCK"),
            Arrays.asList(Arrays.stream(CooldownType.values()).map(Enum::name).toArray(String[]::new)));
    }

    @Test
    void legacyLunarFacadeAndWrappersAreRemoved() {
        String[] removed = {
            "me.qiooip.lazarus.lunarclient.LunarClientManager",
            "me.qiooip.lazarus.lunarclient.cooldown.CooldownManager",
            "me.qiooip.lazarus.lunarclient.cooldown.LunarClientCooldown",
            "me.qiooip.lazarus.lunarclient.waypoint.WaypointManager",
            "me.qiooip.lazarus.lunarclient.waypoint.LunarClientWaypoint",
            "me.qiooip.lazarus.lunarclient.waypoint.PlayerWaypointType",
            "me.qiooip.lazarus.lunarclient.task.TeamViewTask"
        };
        for(String name : removed) {
            assertThrows(ClassNotFoundException.class, () -> Class.forName(name), name);
        }
        assertNotNull(CooldownType.APPLE);
    }
}
