package me.qiooip.lazarus.modules.goldenapple.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.AppleTimer;
import me.qiooip.lazarus.timer.scoreboard.GAppleTimer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyGoldenAppleTimersTest {

    @Test
    void delegatesToTimerManagerAppleAndGAppleTimers() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            AppleTimer apple = mock(AppleTimer.class);
            GAppleTimer gapple = mock(GAppleTimer.class);
            Player player = mock(Player.class);
            when(manager.getAppleTimer()).thenReturn(apple);
            when(manager.getGAppleTimer()).thenReturn(gapple);
            when(apple.isActive(player)).thenReturn(true, false);
            when(apple.getTimeLeft(player)).thenReturn("NTL");
            when(apple.getDynamicTimeLeft(player)).thenReturn("NDT");
            when(gapple.isActive(player)).thenReturn(true, false);
            when(gapple.getDynamicTimeLeft(player)).thenReturn("EDT");
            field.set(null, manager);
            LegacyGoldenAppleTimers timers = new LegacyGoldenAppleTimers();

            assertTrue(timers.isNormalActive(player));
            timers.activateNormal(player);
            assertEquals("NTL", timers.normalTimeLeft(player));
            assertEquals("NDT", timers.normalDynamicTimeLeft(player));
            assertFalse(timers.isNormalActive(player));
            assertTrue(timers.isEnchantedActive(player));
            timers.activateEnchanted(player);
            assertEquals("EDT", timers.enchantedDynamicTimeLeft(player));
            assertFalse(timers.isEnchantedActive(player));

            verify(apple).activate(player);
            verify(gapple).activate(player);
            verify(manager, org.mockito.Mockito.times(5)).getAppleTimer();
            verify(manager, org.mockito.Mockito.times(4)).getGAppleTimer();
        } finally {
            field.set(null, old);
        }
    }
}
