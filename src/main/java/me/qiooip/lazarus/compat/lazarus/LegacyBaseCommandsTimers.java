package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyBaseCommandsTimers implements BaseCommandsTimers {

    @Override
    public boolean isCombatTagged(Player player) {
        return TimerManager.getInstance().getCombatTagTimer().isActive(player);
    }
}
