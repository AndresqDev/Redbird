package me.qiooip.lazarus.modules.cobwebremover.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyCobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverTask;
import me.qiooip.lazarus.modules.cobwebremover.support.TestBukkitServer;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyCobwebRemoverSchedulerTest {

    @Test
    void asyncTimerAndSyncDelegateToBukkitScheduler() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            BukkitScheduler scheduler = server.scheduler();
            Plugin plugin = mock(Plugin.class);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            Runnable runnable = mock(Runnable.class);
            when(scheduler.runTaskTimerAsynchronously(plugin, runnable, 0L, 20L))
                .thenReturn(bukkitTask);
            LegacyCobwebRemoverScheduler adapter = new LegacyCobwebRemoverScheduler(plugin);

            CobwebRemoverTask task = adapter.runAsyncTimer(runnable, 0L, 20L);

            assertNotNull(task);
            verify(scheduler).runTaskTimerAsynchronously(plugin, runnable, 0L, 20L);
            task.cancel();
            verify(bukkitTask).cancel();

            AtomicBoolean ran = new AtomicBoolean();
            doAnswer(invocation -> {
                invocation.getArgument(1, Runnable.class).run();
                return null;
            }).when(scheduler).runTask(any(), any(Runnable.class));
            assertFalse(ran.get());
            adapter.sync(() -> ran.set(true));
            verify(scheduler).runTask(any(), any(Runnable.class));
            assertTrue(ran.get());
        }
    }
}
