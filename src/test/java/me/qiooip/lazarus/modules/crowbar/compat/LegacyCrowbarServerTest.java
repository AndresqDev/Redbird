package me.qiooip.lazarus.modules.crowbar.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCrowbarServer;
import me.qiooip.lazarus.modules.crowbar.support.TestBukkitServer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyCrowbarServerTest {

    @Test
    void getPlayerDelegatesToBukkit() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player target = mock(Player.class);
            when(server.server().getPlayer("Target")).thenReturn(target);
            LegacyCrowbarServer bukkit = new LegacyCrowbarServer();
            assertSame(target, bukkit.getPlayer("Target"));
            assertNull(bukkit.getPlayer("Ghost"));
        }
    }
}
