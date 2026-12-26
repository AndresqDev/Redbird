package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Map<String, Player> players = new HashMap<>();
    private final Map<UUID, OfflinePlayer> offline = new HashMap<>();
    private final List<Runnable> asyncTasks = new ArrayList<>();
    private final List<String> schedulerMethods = new ArrayList<>();
    private final TestConsoleSender console;
    private final Server server;
    private final BukkitScheduler scheduler;
    private int maxPlayers = 20;

    public TestBukkitServer() {
        try {
            this.field = Bukkit.class.getDeclaredField("server");
            this.field.setAccessible(true);
            this.previous = (Server) this.field.get(null);
            this.server = mock(Server.class);
            this.scheduler = mock(BukkitScheduler.class);
            when(this.server.getScheduler()).thenReturn(this.scheduler);
            this.console = new TestConsoleSender();
            when(this.server.getConsoleSender()).thenReturn(this.console.asSender());
            when(this.server.getMaxPlayers()).thenAnswer(invocation -> this.maxPlayers);
            when(this.server.getPlayer(anyString())).thenAnswer(invocation ->
                this.players.get(invocation.getArgument(0)));
            when(this.server.getOfflinePlayer(any(UUID.class))).thenAnswer(invocation ->
                this.offline.get(invocation.getArgument(0)));
            when(this.server.getName()).thenReturn("TestServer");
            doAnswer(invocation -> {
                this.schedulerMethods.add(invocation.getMethod().getName());
                this.asyncTasks.add(invocation.getArgument(1));
                return null;
            }).when(this.scheduler).runTaskAsynchronously(any(), any(Runnable.class));
            doAnswer(invocation -> {
                this.schedulerMethods.add(invocation.getMethod().getName());
                this.asyncTasks.add(invocation.getArgument(1));
                return null;
            }).when(this.scheduler).runTask(any(), any(Runnable.class));

            this.field.set(null, TestServerProxy.wrap(this.server));
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public Map<String, Player> players() {
        return this.players;
    }

    public Map<UUID, OfflinePlayer> offline() {
        return this.offline;
    }

    public List<Runnable> asyncTasks() {
        return this.asyncTasks;
    }

    public List<String> schedulerMethods() {
        return this.schedulerMethods;
    }

    public TestConsoleSender console() {
        return this.console;
    }

    public void maxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public void runAsyncTasks() {
        List<Runnable> tasks = new ArrayList<>(this.asyncTasks);
        this.asyncTasks.clear();
        for(Runnable task : tasks) {
            task.run();
        }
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
