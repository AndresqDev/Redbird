package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.testsupport.TestServerProxy;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.inventory.meta.ItemMeta;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class TestBukkitServer implements AutoCloseable {

    private final Field field;
    private final Server previous;
    private final Server server;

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
            when(itemFactory.getItemMeta(any(Material.class))).thenAnswer(invocation ->
                createMeta());
            when(itemFactory.isApplicable(any(ItemMeta.class), any(Material.class)))
                .thenReturn(true);
            when(itemFactory.asMetaFor(any(ItemMeta.class), any(Material.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
            when(itemFactory.equals(any(), any())).thenReturn(false);
            TestBukkitServer handle = new TestBukkitServer(field, previous, server);
            field.set(null, TestServerProxy.wrap(server));
            return handle;
        } catch(ReflectiveOperationException error) {
            throw new IllegalStateException(error);
        }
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
