package me.qiooip.lazarus.modules.inventory.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyInventoryServer;
import me.qiooip.lazarus.modules.inventory.support.TestBukkitServer;
import me.qiooip.lazarus.modules.inventory.support.TestInventoryPlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

class LegacyInventoryServerTest {

    @Test
    void playerLookupDelegatesToBukkit() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestInventoryPlayer target = new TestInventoryPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            LegacyInventoryServer inventoryServer = new LegacyInventoryServer();

            assertSame(target.asPlayer(), inventoryServer.getPlayer("Target"));
            assertNull(inventoryServer.getPlayer("Ghost"));
        }
    }
}
