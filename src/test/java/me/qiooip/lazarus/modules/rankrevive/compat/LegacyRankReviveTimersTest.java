package me.qiooip.lazarus.modules.rankrevive.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyRankReviveTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.RankReviveTimer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyRankReviveTimersTest {

    @Test
    void delegatesToTimerManagerRankReviveTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            RankReviveTimer timer = mock(RankReviveTimer.class);
            Player player = mock(Player.class);
            when(manager.getRankReviveTimer()).thenReturn(timer);
            when(timer.isActive(player)).thenReturn(true, false);
            when(timer.getDynamicTimeLeft(player)).thenReturn("29 minutes");
            field.set(null, manager);
            LegacyRankReviveTimers timers = new LegacyRankReviveTimers();

            assertTrue(timers.isActive(player));
            assertFalse(timers.isActive(player));
            assertEquals("29 minutes", timers.dynamicTimeLeft(player));
            timers.activate(player, 1800);

            verify(timer, times(2)).isActive(player);
            verify(timer).getDynamicTimeLeft(player);
            verify(timer).activate(player, 1800);
            verify(manager, times(4)).getRankReviveTimer();
        } finally {
            field.set(null, old);
        }
    }
}
