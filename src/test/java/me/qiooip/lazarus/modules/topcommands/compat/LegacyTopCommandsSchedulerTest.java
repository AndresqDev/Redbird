package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.TestBukkitServer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyTopCommandsSchedulerTest {

    @Test
    void schedulesThroughBukkitAsyncScheduler() {
        try(TestBukkitServer bukkit = new TestBukkitServer()) {
            boolean[] ran = {false};
            int[] order = {0};
            LegacyTopCommandsScheduler scheduler = new LegacyTopCommandsScheduler();

            scheduler.async(() -> {
                order[0] = order[0] * 10 + 1;
                ran[0] = true;
            });
            scheduler.async(() -> order[0] = order[0] * 10 + 2);

            assertFalse(ran[0]);
            assertEquals(2, bukkit.asyncTasks().size());
            assertEquals(2, bukkit.schedulerMethods().stream()
                .filter(name -> name.equals("runTaskAsynchronously")).count());

            bukkit.runAsyncTasks();
            assertTrue(ran[0]);
            assertEquals(12, order[0]);
            assertTrue(bukkit.asyncTasks().isEmpty());
        }
    }
}
