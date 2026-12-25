package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.logout.api.LogoutTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.LogoutTimer;
import org.bukkit.entity.Player;

public final class LegacyLogoutTimers implements LogoutTimers {

    @Override
    public boolean isActive(Player player) {
        return this.timer().isActive(player);
    }

    @Override
    public void cancel(Player player) {
        this.timer().cancel(player);
    }

    @Override
    public void activate(Player player) {
        this.timer().activate(player);
    }

    private LogoutTimer timer() {
        return TimerManager.getInstance().getLogoutTimer();
    }
}
