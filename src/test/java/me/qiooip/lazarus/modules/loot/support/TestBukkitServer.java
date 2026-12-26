package me.qiooip.lazarus.modules.loot.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Field;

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
    private RuntimeException createInventoryFailure;

    private TestBukkitServer(Field field, Server previous, Server server) {
        this.field = field;
        this.previous = previous;
        this.server = server;
    }

    public static TestBukkitServer install() {
        try {
            Field field = Bukkit.class.getDeclaredField("server");
            field.setAccessible(true);
            Server previous = (Server) field.get(null);
            Server server = mock(Server.class);
            ItemFactory itemFactory = mock(ItemFactory.class);

            when(server.getItemFactory()).thenReturn(itemFactory);
            when(itemFactory.getItemMeta(any(Material.class))).thenAnswer(invocation -> createMeta());
            when(itemFactory.isApplicable(any(ItemMeta.class), any(Material.class))).thenReturn(true);
            when(itemFactory.asMetaFor(any(ItemMeta.class), any(Material.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

            TestBukkitServer handle = new TestBukkitServer(field, previous, server);

            doAnswer(invocation -> {
                if(handle.createInventoryFailure != null) {
                    throw handle.createInventoryFailure;
                }
                int size = ((Integer) invocation.getArgument(1)).intValue();
                String name = (String) invocation.getArgument(2);
                return TestInventories.create(size, name);
            }).when(server).createInventory(isNull(), anyInt(), anyString());

            field.set(null, TestServerProxy.wrap(server));
            return handle;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
    }

    public Server server() {
        return this.server;
    }

    public void failCreateInventory(RuntimeException failure) {
        this.createInventoryFailure = failure;
    }

    private static ItemMeta createMeta() {
        ItemMeta meta = mock(ItemMeta.class);
        String[] displayName = new String[1];

        doAnswer(invocation -> {
            displayName[0] = (String) invocation.getArgument(0);
            return null;
        }).when(meta).setDisplayName(anyString());
        when(meta.getDisplayName()).thenAnswer(invocation -> displayName[0]);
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
