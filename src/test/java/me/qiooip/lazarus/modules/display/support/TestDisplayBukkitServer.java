package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestDisplayBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final PluginManager pluginManager;
    private final BukkitScheduler scheduler;
    public final List<Player> online = new ArrayList<>();
    public final List<Listener> listeners = new ArrayList<>();
    public final List<Runnable> syncTasks = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();
    public final List<DelayedTask> delayedTasks = new ArrayList<>();
    public int maxPlayers = 100;

    private TestDisplayBukkitServer(Field field, Server previous, Server server,
                                    PluginManager pluginManager, BukkitScheduler scheduler) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.pluginManager = pluginManager;
        this.scheduler = scheduler;
    }

    public static TestDisplayBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            Server server = mock(Server.class);
            PluginManager pluginManager = mock(PluginManager.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            BukkitTask task = mock(BukkitTask.class);
            TestDisplayBukkitServer handle = new TestDisplayBukkitServer(field, previous, server,
                pluginManager, scheduler);

            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getMaxPlayers()).thenAnswer(invocation -> handle.maxPlayers);
            when(scheduler.runTask(any(Plugin.class), any(Runnable.class))).thenAnswer(invocation -> {
                handle.syncTasks.add(invocation.getArgument(1));
                return task;
            });
            when(scheduler.runTaskAsynchronously(any(Plugin.class), any(Runnable.class))).thenAnswer(invocation -> {
                handle.asyncTasks.add(invocation.getArgument(1));
                return task;
            });
            when(scheduler.runTaskLater(any(Plugin.class), any(Runnable.class), anyLong())).thenAnswer(invocation -> {
                handle.delayedTasks.add(new DelayedTask(invocation.getArgument(1), invocation.getArgument(2), false));
                return task;
            });
            when(scheduler.runTaskLaterAsynchronously(any(Plugin.class), any(Runnable.class), anyLong())).thenAnswer(invocation -> {
                handle.delayedTasks.add(new DelayedTask(invocation.getArgument(1), invocation.getArgument(2), true));
                return task;
            });
            doAnswer(invocation -> {
                handle.listeners.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).registerEvents(any(Listener.class), any(Plugin.class));

            field.set(null, TestServerProxy.wrap(server, () -> handle.online));
            return handle;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public Server server() {
        return this.server;
    }

    public PluginManager pluginManager() {
        return this.pluginManager;
    }

    public BukkitScheduler scheduler() {
        return this.scheduler;
    }

    @Override
    public void close() {
        try {
            this.field.set(null, this.previous);
        } catch(IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    public static final class DelayedTask {

        public final Runnable runnable;
        public final long delay;
        public final boolean async;

        private DelayedTask(Runnable runnable, long delay, boolean async) {
            this.runnable = runnable;
            this.delay = delay;
            this.async = async;
        }
    }
}
