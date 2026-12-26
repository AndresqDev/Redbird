package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.api.TopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTopCommandsCooldownsTest {

    @Test
    void resolvesCooldownTimerOnceAndDelegatesOperations() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CooldownTimer timer = mock(CooldownTimer.class);
            when(manager.getCooldownTimer()).thenReturn(timer);
            field.set(null, manager);

            LegacyTopCommandsCooldowns cooldowns = new LegacyTopCommandsCooldowns();
            TopCommandsCooldowns.Cooldown cooldown = cooldowns.cooldown();
            verify(manager, times(1)).getCooldownTimer();

            TestPlayer player = new TestPlayer("Player");
            when(timer.isActive(player.asPlayer(), "REPORT")).thenReturn(true);
            when(timer.getTimeLeft(player.asPlayer(), "REPORT")).thenReturn("12.34");

            assertTrue(cooldown.isActive(player.asPlayer(), "REPORT"));
            assertEquals("12.34", cooldown.timeLeft(player.asPlayer(), "REPORT"));
            cooldown.activate(player.asPlayer(), "REPORT", 30, "message");

            verify(timer).activate(player.asPlayer(), "REPORT", 30, "message");
            verify(manager, times(1)).getCooldownTimer();
        } finally {
            field.set(null, old);
        }
    }
}
