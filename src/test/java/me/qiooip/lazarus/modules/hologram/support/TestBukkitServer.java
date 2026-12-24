package me.qiooip.lazarus.modules.hologram.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final List<Player> onlinePlayers;
    private final Map<UUID, Player> playersByUuid;
    private final Map<String, Player> playersByName;

    private TestBukkitServer(Field field, Server previous, Server server, BukkitScheduler scheduler,
                             PluginManager pluginManager, List<Player> onlinePlayers,
                             Map<UUID, Player> playersByUuid, Map<String, Player> playersByName) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.onlinePlayers = onlinePlayers;
        this.playersByUuid = playersByUuid;
        this.playersByName = playersByName;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            Server server = mock(Server.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            List<Player> onlinePlayers = new ArrayList<>();
            Map<UUID, Player> playersByUuid = new HashMap<>();
            Map<String, Player> playersByName = new HashMap<>();

            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getName()).thenReturn("Test");
            doReturn(onlinePlayers).when(server).getOnlinePlayers();
            when(server.getPlayer(any(UUID.class))).thenAnswer(invocation -> playersByUuid.get(invocation.getArgument(0)));
            when(server.getPlayer(any(String.class))).thenAnswer(invocation -> playersByName.get(invocation.getArgument(0)));

            TestBukkitServer handle = new TestBukkitServer(field, previous, server, scheduler,
                pluginManager, onlinePlayers, playersByUuid, playersByName);
            field.set(null, server);
            return handle;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public Server server() {
        return this.server;
    }

    public BukkitScheduler scheduler() {
        return this.scheduler;
    }

    public PluginManager pluginManager() {
        return this.pluginManager;
    }

    public void addOnline(TestPlayer player) {
        this.onlinePlayers.add(player.asPlayer());
        this.playersByUuid.put(player.getUniqueId(), player.asPlayer());
        this.playersByName.put(player.getName(), player.asPlayer());
    }

    public void addOnline(Player player, String name) {
        this.onlinePlayers.add(player);
        this.playersByUuid.put(player.getUniqueId(), player);
        this.playersByName.put(name, player);
    }

    public void removeOnline(TestPlayer player) {
        this.onlinePlayers.remove(player.asPlayer());
        this.playersByUuid.remove(player.getUniqueId());
        this.playersByName.remove(player.getName());
    }

    public Collection<? extends Player> onlinePlayers() {
        return this.onlinePlayers;
    }

    @Override
    public void close() {
        try {
            this.field.set(null, this.previous);
        } catch(IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }
}
