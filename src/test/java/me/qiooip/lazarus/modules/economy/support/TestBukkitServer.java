package me.qiooip.lazarus.modules.economy.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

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
            PluginManager pluginManager = (PluginManager) Proxy.newProxyInstance(
                PluginManager.class.getClassLoader(),
                new Class<?>[] {PluginManager.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "callEvent":
                            events.add((Event) args[0]);
                            return null;
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "test-plugin-manager";
                        default:
                            return EconomyTestSupport.defaultValue(method.getReturnType());
                    }
                });
            Server server = (Server) Proxy.newProxyInstance(
                Server.class.getClassLoader(),
                new Class<?>[] {Server.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getPluginManager":
                            return pluginManager;
                        case "getName":
                            return "Test";
                        case "equals":
                            return proxy == args[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "test-server";
                        default:
                            return EconomyTestSupport.defaultValue(method.getReturnType());
                    }
                });
            field.set(null, server);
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
