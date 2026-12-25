package me.qiooip.lazarus.modules.eotw.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final List<Event> events;

    private TestBukkitServer(Field field, Server previous, Server server,
                             BukkitScheduler scheduler, PluginManager pluginManager,
                             List<Event> events) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.events = events;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            Server server = mock(Server.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            List<Event> events = new ArrayList<>();

            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getName()).thenReturn("Test");

            doAnswer(invocation -> {
                events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            TestBukkitServer handle = new TestBukkitServer(field, previous, server, scheduler,
                pluginManager, events);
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

    public List<Event> events() {
        return this.events;
    }

    public void setOnlinePlayers(Collection<Player> players) {
        doReturn(players).when(this.server).getOnlinePlayers();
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
