package me.qiooip.lazarus.modules.staffcommands.support;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestStaffCommandsBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final ConsoleCommandSender console;
    public final Map<String, Player> playersByName = new HashMap<>();
    public final Map<UUID, Player> playersByUuid = new HashMap<>();
    public final List<Player> online = new ArrayList<>();
    public final List<World> worlds = new ArrayList<>();
    public final List<Event> events = new ArrayList<>();
    public final List<String> consoleMessages = new ArrayList<>();
    public int viewDistance;
    public double[] tps = new double[] { 20.0, 20.0, 20.0 };

    private TestStaffCommandsBukkitServer(
        Field field,
        Server previous,
        Server server,
        BukkitScheduler scheduler,
        PluginManager pluginManager,
        ConsoleCommandSender console
    ) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.console = console;
    }

    public static TestStaffCommandsBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            ServerHandler handler = new ServerHandler();

            TestStaffCommandsBukkitServer handle = new TestStaffCommandsBukkitServer(field, previous, null,
                scheduler, pluginManager, console);
            Server server = TestServerFactory.create(handler);
            handle.server = server;
            handler.owner = handle;

            doAnswer(invocation -> {
                handle.events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));
            doAnswer(invocation -> {
                String message = invocation.getArgument(0);
                if(message != null) {
                    handle.consoleMessages.add(message);
                }
                return null;
            }).when(console).sendMessage(anyString());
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

    @Override
    public void close() {
        try {
            this.field.set(null, this.previous);
        } catch(IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    public static Object dispatch(Object handler, String name, String descriptor, Object[] args) {
        return ((ServerHandler) handler).handle(name, descriptor, args);
    }

    private static Object defaultValue(String descriptor) {
        char type = descriptor.charAt(descriptor.indexOf(')') + 1);
        switch(type) {
            case 'Z':
                return false;
            case 'B':
                return (byte) 0;
            case 'C':
                return (char) 0;
            case 'S':
                return (short) 0;
            case 'I':
                return 0;
            case 'J':
                return 0L;
            case 'F':
                return 0.0F;
            case 'D':
                return 0.0D;
            default:
                return null;
        }
    }

    private static final class ServerHandler {

        private TestStaffCommandsBukkitServer owner;

        private Object handle(String name, String descriptor, Object[] args) {
            switch(name) {
                case "getScheduler":
                    return this.owner.scheduler;
                case "getPluginManager":
                    return this.owner.pluginManager;
                case "getConsoleSender":
                    return this.owner.console;
                case "getOnlinePlayers":
                    if(descriptor.endsWith("Ljava/util/Collection;")) {
                        return this.owner.online;
                    }
                    return this.owner.online.toArray(new Player[0]);
                case "getWorlds":
                    return this.owner.worlds;
                case "getViewDistance":
                    return this.owner.viewDistance;
                case "spigot":
                    return new TestSpigot(this.owner.tps);
                case "getPlayer":
                    if(args[0] instanceof String) {
                        return this.owner.playersByName.get(args[0]);
                    }
                    return this.owner.playersByUuid.get(args[0]);
                case "getPlayerExact":
                    return this.owner.playersByName.get(args[0]);
                case "getName":
                    return "Test";
                case "getLogger":
                    return Logger.getAnonymousLogger();
                case "equals":
                    return false;
                case "hashCode":
                    return System.identityHashCode(this);
                case "toString":
                    return "TestStaffCommandsServer";
                default:
                    return defaultValue(descriptor);
            }
        }
    }

    private static final class TestSpigot extends Server.Spigot {

        private final double[] tps;

        private TestSpigot(double[] tps) {
            this.tps = tps;
        }

        @Override
        public double[] getTPS() {
            return this.tps;
        }
    }
}
