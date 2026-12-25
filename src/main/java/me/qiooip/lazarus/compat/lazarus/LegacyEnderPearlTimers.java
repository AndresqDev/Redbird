package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.EnderPearlTimer;
import org.bukkit.entity.Player;

public final class LegacyEnderPearlTimers implements EnderPearlTimers {

    @Override
    public boolean isActive(Player player) {
        return this.timer().isActive(player);
    }

    @Override
    public String timeLeft(Player player) {
        return this.timer().getTimeLeft(player);
    }

    @Override
    public void activate(Player player, int delay) {
        this.timer().activate(player, delay);
    }

    @Override
    public void cancel(Player player) {
        this.timer().cancel(player);
    }

    private EnderPearlTimer timer() {
        return TimerManager.getInstance().getEnderPearlTimer();
    }
}
