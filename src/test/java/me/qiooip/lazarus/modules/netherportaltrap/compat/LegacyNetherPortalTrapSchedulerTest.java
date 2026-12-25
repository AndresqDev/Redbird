package me.qiooip.lazarus.modules.netherportaltrap.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyNetherPortalTrapScheduler;
import me.qiooip.lazarus.modules.netherportaltrap.support.TestBukkitServer;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

class LegacyNetherPortalTrapSchedulerTest {

    @Test
    void syncDelegatesToBukkitSchedulerRunTask() {
        try(TestBukkitServer server = TestBukkitServer.install()) {
            BukkitScheduler scheduler = server.scheduler();
            AtomicBoolean ran = new AtomicBoolean();
            doAnswer(invocation -> {
                invocation.getArgument(1, Runnable.class).run();
                return null;
            }).when(scheduler).runTask(any(), any(Runnable.class));
            LegacyNetherPortalTrapScheduler adapter = new LegacyNetherPortalTrapScheduler();

            assertFalse(ran.get());
            adapter.sync(() -> ran.set(true));

            verify(scheduler).runTask(any(), any(Runnable.class));
            assertTrue(ran.get());
        }
    }
}
