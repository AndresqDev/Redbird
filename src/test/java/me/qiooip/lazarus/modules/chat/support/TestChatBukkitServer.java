package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestChatBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final ServicesManager servicesManager;
    private final ConsoleCommandSender console;
    public final List<Player> online = new ArrayList<>();
    public final List<String> consoleMessages = new ArrayList<>();

    private TestChatBukkitServer(Field field, Server previous, Server server,
                                 BukkitScheduler scheduler, PluginManager pluginManager,
                                 ServicesManager servicesManager, ConsoleCommandSender console) {
        this.field = field;
        this.previous = previous;
        this.server = server;
        this.scheduler = scheduler;
        this.pluginManager = pluginManager;
        this.servicesManager = servicesManager;
        this.console = console;
    }

    public static TestChatBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            Server server = mock(Server.class);
            BukkitScheduler scheduler = mock(BukkitScheduler.class);
            PluginManager pluginManager = mock(PluginManager.class);
            ServicesManager servicesManager = mock(ServicesManager.class);
            ConsoleCommandSender console = mock(ConsoleCommandSender.class);
            TestChatBukkitServer handle = new TestChatBukkitServer(field, previous, server,
                scheduler, pluginManager, servicesManager, console);

            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getServicesManager()).thenReturn(servicesManager);
            when(server.getConsoleSender()).thenReturn(console);
            doAnswer(invocation -> {
                handle.consoleMessages.add(invocation.getArgument(0));
                return null;
            }).when(console).sendMessage(anyString());

            field.set(null, TestServerProxy.wrap(server, () -> handle.online));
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

    public ServicesManager servicesManager() {
        return this.servicesManager;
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
}
