package me.qiooip.lazarus.modules.recipes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRecipesUpdater;
import me.qiooip.lazarus.modules.recipes.support.TestBukkitServer;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LegacyRecipesUpdaterTest {

    @Test
    void updateInventoryRunsTaskSyncForPlayer() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            BukkitScheduler scheduler = server.scheduler();
            doAnswer(invocation -> {
                invocation.getArgument(1, Runnable.class).run();
                return null;
            }).when(scheduler).runTask(any(), any(Runnable.class));
            Player player = mock(Player.class);
            LegacyRecipesUpdater updater = new LegacyRecipesUpdater();

            updater.updateInventory(player);

            verify(scheduler).runTask(any(), any(Runnable.class));
            verify(player).updateInventory();
        }
    }
}
