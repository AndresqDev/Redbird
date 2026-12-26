package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.event.Event;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitScheduler;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;
    private final BukkitScheduler scheduler;
    private final PluginManager pluginManager;
    private final List<Event> events;

    private TestBukkitServer(Field field, Server previous, Server server, BukkitScheduler scheduler,
                             PluginManager pluginManager, List<Event> events) {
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
            ItemFactory itemFactory = mock(ItemFactory.class);
            List<Event> events = new ArrayList<>();

            when(server.getScheduler()).thenReturn(scheduler);
            when(server.getPluginManager()).thenReturn(pluginManager);
            when(server.getName()).thenReturn("Test");
            when(server.getMaxPlayers()).thenReturn(20);
            when(server.getItemFactory()).thenReturn(itemFactory);

            when(itemFactory.getItemMeta(any(Material.class))).thenAnswer(invocation -> createMeta());
            when(itemFactory.isApplicable(any(ItemMeta.class), any(Material.class))).thenReturn(true);
            when(itemFactory.asMetaFor(any(ItemMeta.class), any(Material.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
            when(itemFactory.equals(any(), any())).thenAnswer(invocation ->
                Objects.equals(invocation.getArgument(0), invocation.getArgument(1)));

            doAnswer(invocation -> {
                events.add(invocation.getArgument(0));
                return null;
            }).when(pluginManager).callEvent(any(Event.class));

            doAnswer(invocation -> {
                int size = ((Integer) invocation.getArgument(1)).intValue();
                String name = (String) invocation.getArgument(2);
                return TestInventories.create(size, name);
            }).when(server).createInventory(isNull(), anyInt(), anyString());

            TestBukkitServer handle = new TestBukkitServer(field, previous, server, scheduler,
                pluginManager, events);
            field.set(null, TestServerProxy.wrap(server));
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

    private static ItemMeta createMeta() {
        ItemMeta meta = mock(ItemMeta.class);
        String[] displayName = new String[1];
        List<String>[] lore = new List[1];

        when(meta.hasDisplayName()).thenAnswer(invocation -> displayName[0] != null);
        when(meta.getDisplayName()).thenAnswer(invocation -> displayName[0]);
        doAnswer(invocation -> {
            displayName[0] = invocation.getArgument(0);
            return null;
        }).when(meta).setDisplayName(anyString());

        when(meta.hasLore()).thenAnswer(invocation -> lore[0] != null);
        when(meta.getLore()).thenAnswer(invocation -> lore[0]);
        doAnswer(invocation -> {
            List<String> value = invocation.getArgument(0);
            lore[0] = value == null ? null : new ArrayList<>(value);
            return null;
        }).when(meta).setLore(any());
        when(meta.clone()).thenReturn(meta);

        return meta;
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
