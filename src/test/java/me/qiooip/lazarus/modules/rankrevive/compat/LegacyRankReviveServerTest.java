package me.qiooip.lazarus.modules.rankrevive.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveServer;
import me.qiooip.lazarus.modules.rankrevive.support.TestBukkitServer;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRankReviveServerTest {

    @Test
    void findsOfflinePlayerAndSchedulesAsyncTaskThroughBukkit() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            OfflinePlayer target = mock(OfflinePlayer.class);
            when(server.server().getOfflinePlayer("Target")).thenReturn(target);
            LegacyRankReviveServer adapter = new LegacyRankReviveServer(plugin);

            assertSame(target, adapter.findOfflinePlayer("Target"));

            Runnable task = () -> {
            };
            adapter.runAsync(task);
            verify(server.scheduler()).runTaskAsynchronously(plugin, task);
        }
    }
}
