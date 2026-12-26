package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final PluginManager pluginManager;
    private final BukkitScheduler scheduler;
    private final List<Listener> listeners;
    private final List<Event> events;
    private final Map<UUID, Player> onlineByUuid;
    private final Map<String, Player> onlineByName;
    private final Map<UUID, OfflinePlayer> offlineByUuid;
    private final Map<String, OfflinePlayer> offlineByName;
    public Consumer<Event> beforeDispatch;
    public Consumer<Event> afterDispatch;

    private TestBukkitServer(
        Field field,
        Server previous,
        Server server,
        PluginManager pluginManager,
        BukkitScheduler scheduler,
        List<Listener> listeners,
        List<Event> events,
        Map<UUID, Player> onlineByUuid,
        Map<String, Player> onlineByName,
        Map<UUID, OfflinePlayer> offlineByUuid,
        Map<String, OfflinePlayer> offlineByName
    ) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.pluginManager = pluginManager;
        this.scheduler = scheduler;
        this.listeners = listeners;
        this.events = events;
        this.onlineByUuid = onlineByUuid;
        this.onlineByName = onlineByName;
        this.offlineByUuid = offlineByUuid;
        this.offlineByName = offlineByName;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);

            Server server = mock(Server.class);
            PluginManager pluginManager = mock(PluginManager.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            List<Listener> listeners = new ArrayList<>();
            List<Event> events = new ArrayList<>();
            Map<UUID, Player> onlineByUuid = new HashMap<>();
            Map<String, Player> onlineByName = new HashMap<>();
            Map<UUID, OfflinePlayer> offlineByUuid = new HashMap<>();
            Map<String, OfflinePlayer> offlineByName = new HashMap<>();
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);

            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getName()).thenReturn("Test");
            when(server.getConsoleSender()).thenReturn(console);
            when(server.getPlayer(any(UUID.class))).thenAnswer(invocation -> onlineByUuid.get(invocation.getArgument(0)));
            when(server.getPlayerExact(anyString())).thenAnswer(invocation -> onlineByName.get(invocation.getArgument(0)));
            when(server.getOfflinePlayer(any(UUID.class)))
                .thenAnswer(invocation -> offlineByUuid.get(invocation.getArgument(0)));
            when(server.getOfflinePlayer(anyString()))
                .thenAnswer(invocation -> offlineByName.get(invocation.getArgument(0)));

            when(scheduler.runTask(any(Plugin.class), any(Runnable.class))).thenReturn(bukkitTask);
            when(scheduler.runTaskAsynchronously(any(Plugin.class), any(Runnable.class))).thenReturn(bukkitTask);
            when(scheduler.runTaskTimerAsynchronously(any(Plugin.class), any(Runnable.class), anyLong(), anyLong()))
                .thenReturn(bukkitTask);
            when(scheduler.runTaskLater(any(Plugin.class), any(Runnable.class), anyLong())).thenReturn(bukkitTask);

            TestBukkitServer handle = new TestBukkitServer(field, previous, server, pluginManager, scheduler,
                listeners, events, onlineByUuid, onlineByName, offlineByUuid, offlineByName);

            doAnswer(invocation -> {
                listeners.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).registerEvents(any(Listener.class), any(Plugin.class));

            doAnswer(invocation -> {
                Event event = invocation.getArgument(0);
                events.add(event);
                if(handle.beforeDispatch != null) {
                    handle.beforeDispatch.accept(event);
                }
                handle.dispatch(event);
                if(handle.afterDispatch != null) {
                    handle.afterDispatch.accept(event);
                }
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            field.set(null, TestServerProxy.wrap(server));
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

    public List<Event> events() {
        return this.events;
    }

    public List<Listener> listeners() {
        return this.listeners;
    }

    public void registerOnline(TestPlayer player) {
        this.onlineByUuid.put(player.getUniqueId(), player.asPlayer());
        this.onlineByName.put(player.getName(), player.asPlayer());
        this.offlineByUuid.put(player.getUniqueId(), player.asPlayer());
        this.offlineByName.put(player.getName(), player.asPlayer());
    }

    public void registerOffline(TestPlayer player) {
        this.offlineByUuid.put(player.getUniqueId(), player.asPlayer());
        this.offlineByName.put(player.getName(), player.asPlayer());
    }

    private void dispatch(Event event) {
        List<Handler> handlers = new ArrayList<>();
        int listenerOrder = 0;

        for(Listener listener : new ArrayList<>(this.listeners)) {
            for(Method method : listener.getClass().getMethods()) {
                EventHandler annotation = method.getAnnotation(EventHandler.class);
                if(annotation == null || method.getParameterCount() != 1) continue;
                if(!method.getParameterTypes()[0].isInstance(event)) continue;
                handlers.add(new Handler(listener, method, annotation, listenerOrder));
            }
            listenerOrder++;
        }

        handlers.sort(Comparator.comparingInt((Handler handler) -> handler.annotation.priority().ordinal())
            .thenComparingInt(handler -> handler.listenerOrder)
            .thenComparing(handler -> handler.method.getName()));

        for(Handler handler : handlers) {
            if(handler.annotation.ignoreCancelled() && event instanceof Cancellable
                && ((Cancellable) event).isCancelled()) {
                continue;
            }

            try {
                handler.method.invoke(handler.listener, event);
            } catch(IllegalAccessException error) {
                throw new IllegalStateException(error);
            } catch(InvocationTargetException error) {
                Throwable cause = error.getCause();
                if(cause instanceof RuntimeException) throw (RuntimeException) cause;
                if(cause instanceof Error) throw (Error) cause;
                throw new IllegalStateException(cause);
            }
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

    private static final class Handler {

        private final Listener listener;
        private final Method method;
        private final EventHandler annotation;
        private final int listenerOrder;

        private Handler(Listener listener, Method method, EventHandler annotation, int listenerOrder) {
            this.listener = listener;
            this.method = method;
            this.annotation = annotation;
            this.listenerOrder = listenerOrder;
        }
    }
}
