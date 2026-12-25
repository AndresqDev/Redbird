package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.combattag.api.CombatTagTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.CombatTagTimer;
import org.bukkit.entity.Player;

public final class LegacyCombatTagTimers implements CombatTagTimers {

    @Override
    public boolean isActive(Player player) {
        return this.timer().isActive(player);
    }

    @Override
    public void activate(Player player) {
        this.timer().activate(player);
    }

    @Override
    public void cancel(Player player) {
        this.timer().cancel(player);
    }

    private CombatTagTimer timer() {
        return TimerManager.getInstance().getCombatTagTimer();
    }
}
