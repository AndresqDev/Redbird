package me.qiooip.lazarus.modules.eotw.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final ConsoleCommandSender console;
    private final List<Event> events;
    private final List<Player> onlinePlayers;

    private TestBukkitServer(Field field, Server previous, Server server,
                             BukkitScheduler scheduler, PluginManager pluginManager,
                             ConsoleCommandSender console, List<Event> events,
                             List<Player> onlinePlayers) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.console = console;
        this.events = events;
        this.onlinePlayers = onlinePlayers;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            List<Event> events = new ArrayList<>();
            List<Player> onlinePlayers = new ArrayList<>();

            doAnswer(invocation -> {
                events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            Server server = (Server) Proxy.newProxyInstance(Server.class.getClassLoader(),
                new Class<?>[] { Server.class }, (proxy, method, args) -> {
                    String name = method.getName();
                    if(name.equals("getScheduler")) return scheduler;
                    if(name.equals("getPluginManager")) return pluginManager;
                    if(name.equals("getConsoleSender")) return console;
                    if(name.equals("getName") || name.equals("getServerName")) return "Test";
                    if(name.equals("getMaxPlayers")) return 20;
                    if(name.equals("getOnlinePlayers")) {
                        if(method.getReturnType() == Player[].class) {
                            return onlinePlayers.toArray(new Player[0]);
                        }
                        return new ArrayList<>(onlinePlayers);
                    }
                    if(name.equals("getWorlds")) return Collections.emptyList();
                    Class<?> returnType = method.getReturnType();
                    if(returnType == boolean.class) return false;
                    if(returnType == int.class) return 0;
                    if(returnType == long.class) return 0L;
                    return null;
                });

            TestBukkitServer handle = new TestBukkitServer(field, previous, server, scheduler,
                pluginManager, console, events, onlinePlayers);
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

    public ConsoleCommandSender console() {
        return this.console;
    }

    public List<Event> events() {
        return this.events;
    }

    public void setOnlinePlayers(Collection<Player> players) {
        this.onlinePlayers.clear();
        this.onlinePlayers.addAll(players);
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
