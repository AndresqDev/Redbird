package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final List<Event> events;

    private TestBukkitServer(Field field, Server previous, List<Event> events) {
        this.field = field;
        this.previous = previous;
        this.events = events;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            List<Event> events = new ArrayList<>();
            PluginManager pluginManager = mock(PluginManager.class);
            Server server = mock(Server.class);

            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getName()).thenReturn("Test");
            doAnswer(invocation -> {
                events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            field.set(null, TestServerProxy.wrap(server));
            return new TestBukkitServer(field, previous, events);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public List<Event> events() {
        return this.events;
    }

    @Override
    public void close() {
        try {
            this.field.set(null, this.previous);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }
}
