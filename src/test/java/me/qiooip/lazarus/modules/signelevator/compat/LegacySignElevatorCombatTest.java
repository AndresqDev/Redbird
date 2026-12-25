package me.qiooip.lazarus.modules.signelevator.compat;

import me.qiooip.lazarus.compat.lazarus.LegacySignElevatorCombat;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacySignElevatorCombatTest {

    @Test
    void checksLiveCombatTagTimerState() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            CombatTagTimer timer = mock(CombatTagTimer.class);
            when(manager.getCombatTagTimer()).thenReturn(timer);
            field.set(null, manager);
            Player player = mock(Player.class);
            when(timer.isActive(player)).thenReturn(true, false);
            LegacySignElevatorCombat combat = new LegacySignElevatorCombat();
            assertTrue(combat.isTagged(player));
            assertFalse(combat.isTagged(player));
        } finally {
            field.set(null, old);
        }
    }
}
