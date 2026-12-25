package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeServer;
import me.qiooip.lazarus.modules.freeze.support.TestBukkitServer;
import me.qiooip.lazarus.modules.freeze.support.TestConsoleSender;
import me.qiooip.lazarus.modules.freeze.support.TestFreezePlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

class LegacyFreezeServerTest {

    @Test
    void lookupsDelegateToBukkitServer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestConsoleSender console = new TestConsoleSender();
            TestFreezePlayer target = new TestFreezePlayer("Target");
            when(server.server().getConsoleSender()).thenReturn(console);
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            when(server.server().getPlayer(target.getUniqueId())).thenReturn(target.asPlayer());
            LegacyFreezeServer freezeServer = new LegacyFreezeServer();

            assertSame(console, freezeServer.getConsoleSender());
            assertSame(target.asPlayer(), freezeServer.getPlayer("Target"));
            assertSame(target.asPlayer(), freezeServer.getPlayer(target.getUniqueId()));
        }
    }
}
