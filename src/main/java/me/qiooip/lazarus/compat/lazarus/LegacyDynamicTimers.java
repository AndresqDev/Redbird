package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyDynamicTimers implements DynamicTimers {

    @Override
    public boolean isCommandCooldownActive(Player player) {
        return TimerManager.getInstance().getCooldownTimer().isActive(player, "COMMAND");
    }

    @Override
    public void activateCommandCooldown(Player player, int seconds) {
        TimerManager.getInstance().getCooldownTimer().activate(player, "COMMAND", seconds, null);
    }
}
