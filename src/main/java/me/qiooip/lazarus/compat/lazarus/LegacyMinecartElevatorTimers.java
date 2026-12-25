package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyMinecartElevatorTimers implements MinecartElevatorTimers {

    @Override
    public boolean isCombatTagged(Player player) {
        return TimerManager.getInstance().getCombatTagTimer().isActive(player);
    }
}
