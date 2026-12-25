package me.qiooip.lazarus.modules.mapkit.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMapkitInventoryFactory;
import me.qiooip.lazarus.modules.mapkit.support.TestBukkitServer;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyMapkitInventoryFactoryTest {

    @Test
    void createsInventoryThroughBukkitWithNameAndSize() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Inventory inventory = mock(Inventory.class);
            when(server.server().createInventory(null, 9, "§aKit")).thenReturn(inventory);
            assertSame(inventory, new LegacyMapkitInventoryFactory().create("§aKit", 9));
            verify(server.server()).createInventory(null, 9, "§aKit");
        }
    }
}
