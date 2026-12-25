package me.qiooip.lazarus.modules.reboot.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final List<Event> events;
    private final List<Player> onlinePlayers;
    private final State state;

    private TestBukkitServer(Field field, Server previous, Server server,
                             BukkitScheduler scheduler, PluginManager pluginManager,
                             List<Event> events, List<Player> onlinePlayers, State state) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.events = events;
        this.onlinePlayers = onlinePlayers;
        this.state = state;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            List<Event> events = new ArrayList<>();
            List<Player> onlinePlayers = new ArrayList<>();
            State state = new State();

            doAnswer(invocation -> {
                events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            Server server = (Server) Proxy.newProxyInstance(Server.class.getClassLoader(),
                new Class<?>[] { Server.class }, (proxy, method, args) -> {
                    if(method.getName().equals("getScheduler")) {
                        return scheduler;
                    }
                    if(method.getName().equals("getPluginManager")) {
                        return pluginManager;
                    }
                    if(method.getName().equals("getConsoleSender")) {
                        return state.consoleSender;
                    }
                    if(method.getName().equals("getOnlinePlayers")) {
                        if(method.getReturnType() == Player[].class) {
                            return onlinePlayers.toArray(new Player[0]);
                        }
                        return new ArrayList<>(onlinePlayers);
                    }
                    if(method.getName().equals("shutdown")) {
                        state.shutdownCalls++;
                        return null;
                    }
                    if(method.getName().equals("getName")) {
                        return "Test";
                    }
                    return defaultValue(method);
                });

            TestBukkitServer handle = new TestBukkitServer(field, previous, server,
                scheduler, pluginManager, events, onlinePlayers, state);
            field.set(null, server);
            return handle;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    private static Object defaultValue(Method method) {
        Class<?> type = method.getReturnType();
        if(!type.isPrimitive()) {
            if(Collection.class.isAssignableFrom(type)) {
                return new ArrayList<>();
            }
            return null;
        }
        if(type == boolean.class) return false;
        if(type == char.class) return '\0';
        if(type == byte.class) return (byte) 0;
        if(type == short.class) return (short) 0;
        if(type == int.class) return 0;
        if(type == long.class) return 0L;
        if(type == float.class) return 0.0F;
        if(type == double.class) return 0.0D;
        return null;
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

    public void setOnlinePlayers(List<Player> players) {
        this.onlinePlayers.clear();
        this.onlinePlayers.addAll(players);
    }

    public void setConsoleSender(ConsoleCommandSender sender) {
        this.state.consoleSender = sender;
    }

    public int shutdownCalls() {
        return this.state.shutdownCalls;
    }

    @Override
    public void close() {
        try {
            this.field.set(null, this.previous);
        } catch(IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    private static final class State {

        private ConsoleCommandSender consoleSender;
        private int shutdownCalls;
    }
}
