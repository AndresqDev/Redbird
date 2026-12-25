package me.qiooip.lazarus.modules.dragon.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonFactory;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyDragonSpawnStorage;
import me.qiooip.lazarus.config.ConfigFile;
import me.qiooip.lazarus.games.dragon.EnderDragon;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.dragon.support.TestBukkitServer;
import me.qiooip.lazarus.modules.dragon.support.TestConsoleSender;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyDragonAdaptersTest {

    @Test
    void broadcastsDelegateToLegacyMessages() throws Exception {
        Field field = org.bukkit.Bukkit.class.getDeclaredField("server");
        field.setAccessible(true);
        Object old = field.get(null);
        TestConsoleSender console = new TestConsoleSender();
        org.bukkit.Server server = (org.bukkit.Server) java.lang.reflect.Proxy.newProxyInstance(
            org.bukkit.Server.class.getClassLoader(), new Class<?>[] {org.bukkit.Server.class},
            (proxy, method, args) -> {
                if(method.getName().equals("getConsoleSender")) {
                    return console;
                }
                if(method.getName().equals("getOnlinePlayers")) {
                    if(method.getReturnType().isArray()) {
                        return java.lang.reflect.Array.newInstance(method.getReturnType().getComponentType(), 0);
                    }
                    return Collections.emptyList();
                }
                if(method.getReturnType() == boolean.class) {
                    return false;
                }
                if(method.getReturnType() == int.class) {
                    return 0;
                }
                return null;
            });

        try {
            field.set(null, server);

            new LegacyDragonBroadcasts().sendMessage("hello");

            assertEquals(Collections.singletonList("hello"), console.getMessages());
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void factoryRegistersAndSpawnsThroughNmsUtils() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            NmsUtils nms = mock(NmsUtils.class);
            field.set(null, nms);
            Location location = mock(Location.class);
            LootData loot = mock(LootData.class);
            EnderDragon dragon = mock(EnderDragon.class);
            when(nms.spawnEnderDragon(location, loot, "Custom", 321)).thenReturn(dragon);
            LegacyDragonFactory factory = new LegacyDragonFactory();

            factory.register();
            verify(nms).registerEnderDragon();

            assertSame(dragon, factory.spawn(location, loot, "Custom", 321));
            verify(nms).spawnEnderDragon(location, loot, "Custom", 321);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void spawnStorageLoadsAndSavesThroughUtilitiesFile() throws Exception {
        Field lazarusField = Lazarus.class.getDeclaredField("instance");
        lazarusField.setAccessible(true);
        Object oldLazarus = lazarusField.get(null);

        try(TestBukkitServer server = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            ConfigFile utilities = mock(ConfigFile.class);
            when(plugin.getUtilitiesFile()).thenReturn(utilities);
            lazarusField.set(null, plugin);
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(world.getEnvironment()).thenReturn(World.Environment.NORMAL);
            when(server.server().getWorld("world")).thenReturn(world);
            LegacyDragonSpawnStorage storage = new LegacyDragonSpawnStorage();

            when(utilities.getString("ENDER_DRAGON_SPAWN"))
                .thenReturn("world|10.5|64.0|20.5|90.0|-45.0");
            Location loaded = storage.load();

            assertSame(world, loaded.getWorld());
            assertEquals(10.5D, loaded.getX());
            assertEquals(64.0D, loaded.getY());
            assertEquals(20.5D, loaded.getZ());
            assertEquals(90.0F, loaded.getYaw());
            assertEquals(-45.0F, loaded.getPitch());

            when(utilities.getString("ENDER_DRAGON_SPAWN")).thenReturn("");
            assertNull(storage.load());
            when(utilities.getString("ENDER_DRAGON_SPAWN")).thenReturn(null);
            assertNull(storage.load());
            when(server.server().getWorld("world")).thenReturn(null);
            when(utilities.getString("ENDER_DRAGON_SPAWN"))
                .thenReturn("world|10.5|64.0|20.5|90.0|-45.0");
            assertNull(storage.load());

            Location saved = new Location(world, 10.12345D, 64.0D, 20.5678D, 90.556F, -45.444F);
            storage.save(saved);

            verify(utilities).set("ENDER_DRAGON_SPAWN",
                "world|10.123|64.0|20.568|90.56|-45.44");
            verify(utilities).save();
        } finally {
            lazarusField.set(null, oldLazarus);
        }
    }

    @Test
    void playersAdapterUsesBukkitGetPlayer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            when(server.server().getPlayer("Player")).thenReturn(player);
            LegacyDragonPlayers players = new LegacyDragonPlayers();

            assertSame(player, players.findPlayer("Player"));
            assertNull(players.findPlayer("Missing"));
        }
    }
}
