package me.qiooip.lazarus.modules.purge.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyPurgeTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer.PurgeTimerType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyPurgeTimersTest {

    @Test
    void delegatesToTimerManagerPurgeTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            PurgeTimer timer = mock(PurgeTimer.class);
            when(manager.getPurgeTimer()).thenReturn(timer);
            when(timer.isActive(PurgeTimerType.PURGE_TIMER)).thenReturn(true, false);
            when(timer.isActive()).thenReturn(true, false);
            field.set(null, manager);
            LegacyPurgeTimers timers = new LegacyPurgeTimers();

            assertTrue(timers.isPurgeActive());
            assertTrue(timers.isPreTaskOrActive());
            timers.activateInitialDelay(10, 20);
            timers.activatePurge(30);
            timers.cancel();
            assertFalse(timers.isPurgeActive());
            assertFalse(timers.isPreTaskOrActive());

            verify(timer).activate(PurgeTimerType.INITIAL_DELAY, 10, 20);
            verify(timer).activate(PurgeTimerType.PURGE_TIMER, 30, -1);
            verify(timer).cancel();
            verify(manager, times(7)).getPurgeTimer();
        } finally {
            field.set(null, old);
        }
    }
}
