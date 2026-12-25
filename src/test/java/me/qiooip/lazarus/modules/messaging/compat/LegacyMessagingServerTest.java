package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMessagingServer;
import me.qiooip.lazarus.modules.messaging.support.TestBukkitServer;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

class LegacyMessagingServerTest {

    @Test
    void lookupsDelegateToBukkitServer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            TestMessagingPlayer target = new TestMessagingPlayer("Target");
            when(server.server().getPlayer("Target")).thenReturn(target.asPlayer());
            when(server.server().getPlayer(target.getUniqueId())).thenReturn(target.asPlayer());
            LegacyMessagingServer messagingServer = new LegacyMessagingServer();

            assertSame(target.asPlayer(), messagingServer.getPlayer("Target"));
            assertSame(target.asPlayer(), messagingServer.getPlayer(target.getUniqueId()));
        }
    }
}
