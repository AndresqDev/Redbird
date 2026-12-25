package me.qiooip.lazarus.modules.chatcontrol.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatControlCooldowns;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyChatControlCooldownsTest {

    @Test
    void delegatesToTimerManagerCooldownTimer() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            TimerManager manager = mock(TimerManager.class);
            CooldownTimer timer = mock(CooldownTimer.class);
            Player player = mock(Player.class);
            when(manager.getCooldownTimer()).thenReturn(timer);
            when(timer.isActive(player, "CHAT")).thenReturn(true);
            when(timer.getTimeLeft(player, "CHAT")).thenReturn("7");
            field.set(null, manager);
            LegacyChatControlCooldowns cooldowns = new LegacyChatControlCooldowns();

            assertTrue(cooldowns.isActive(player, "CHAT"));
            assertEquals("7", cooldowns.getTimeLeft(player, "CHAT"));
            cooldowns.activate(player, "CHAT", 5);

            verify(timer).isActive(player, "CHAT");
            verify(timer).getTimeLeft(player, "CHAT");
            verify(timer).activate(player, "CHAT", 5, null);
        } finally {
            field.set(null, old);
        }
    }
}
