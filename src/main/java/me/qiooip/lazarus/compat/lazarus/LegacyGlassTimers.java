package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.GlassTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.entity.Player;

public final class LegacyGlassTimers implements GlassTimers {

    @Override
    public boolean isCombatTagActive(Player player) {
        return TimerManager.getInstance().getCombatTagTimer().isActive(player);
    }

    @Override
    public boolean isPvpProtActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }
}
