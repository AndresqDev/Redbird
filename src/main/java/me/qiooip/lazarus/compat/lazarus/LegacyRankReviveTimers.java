package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.rankrevive.api.RankReviveTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.RankReviveTimer;
import org.bukkit.entity.Player;

public final class LegacyRankReviveTimers implements RankReviveTimers {

    @Override
    public boolean isActive(Player player) {
        return this.timer().isActive(player);
    }

    @Override
    public String dynamicTimeLeft(Player player) {
        return this.timer().getDynamicTimeLeft(player);
    }

    @Override
    public void activate(Player player, int seconds) {
        this.timer().activate(player, seconds);
    }

    private RankReviveTimer timer() {
        return TimerManager.getInstance().getRankReviveTimer();
    }
}
