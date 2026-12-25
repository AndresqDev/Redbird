package me.qiooip.lazarus.modules.restore.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRestorePlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyRestoreScheduler;
import me.qiooip.lazarus.modules.restore.support.TestBukkitServer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRestoreAdaptersTest {

    @Test
    void playersLookupDelegatesToBukkitGetPlayer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            when(server.server().getPlayer("Target")).thenReturn(player);
            LegacyRestorePlayers players = new LegacyRestorePlayers();

            assertSame(player, players.findOnline("Target"));
            assertNull(players.findOnline("Ghost"));
        }
    }

    @Test
    void schedulerRunsTaskSynchronouslyWithPlugin() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            Runnable task = mock(Runnable.class);

            new LegacyRestoreScheduler(plugin).runSync(task);

            verify(server.scheduler()).runTask(plugin, task);
        }
    }
}
