package me.qiooip.lazarus.modules.logout.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyLogoutTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.LogoutTimer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyLogoutTimersTest {

    @Test
    void delegatesToTimerManagerLogoutTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            LogoutTimer timer = mock(LogoutTimer.class);
            Player player = mock(Player.class);
            when(manager.getLogoutTimer()).thenReturn(timer);
            when(timer.isActive(player)).thenReturn(true, false);
            field.set(null, manager);
            LegacyLogoutTimers timers = new LegacyLogoutTimers();

            assertTrue(timers.isActive(player));
            timers.activate(player);
            timers.cancel(player);
            assertFalse(timers.isActive(player));

            verify(timer, org.mockito.Mockito.times(2)).isActive(player);
            verify(timer).activate(player);
            verify(timer).cancel(player);
            verify(manager, org.mockito.Mockito.times(4)).getLogoutTimer();
        } finally {
            field.set(null, old);
        }
    }
}
