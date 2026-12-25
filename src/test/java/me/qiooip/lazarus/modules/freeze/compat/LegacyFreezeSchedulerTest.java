package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeScheduler;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduledTask;
import me.qiooip.lazarus.modules.freeze.support.TestBukkitServer;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyFreezeSchedulerTest {

    @Test
    void timerRunsAsyncAndCancelDelegatesToBukkitTask() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            Runnable runnable = mock(Runnable.class);
            when(server.scheduler().runTaskTimerAsynchronously(plugin, runnable, 0L, 200L))
                .thenReturn(bukkitTask);
            LegacyFreezeScheduler scheduler = new LegacyFreezeScheduler(plugin);

            FreezeScheduledTask task = scheduler.runAsyncTimer(runnable, 0L, 200L);

            assertSame(bukkitTask, task);
            verify(server.scheduler()).runTaskTimerAsynchronously(plugin, runnable, 0L, 200L);
            task.cancel();
            verify(bukkitTask).cancel();
        }
    }
}
