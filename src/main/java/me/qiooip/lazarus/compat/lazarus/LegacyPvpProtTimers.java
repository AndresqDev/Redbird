package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyPvpProtTimers implements PvpProtTimers {

    @Override
    public boolean isActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }

    @Override
    public void pause(Player player, boolean pause) {
        TimerManager.getInstance().getPvpProtTimer().pause(player, pause);
    }

    @Override
    public void activate(Player player, Location location) {
        TimerManager.getInstance().getPvpProtTimer().activate(player, location);
    }

    @Override
    public void cancel(Player player) {
        TimerManager.getInstance().getPvpProtTimer().cancel(player);
    }

    @Override
    public void cancelEnderPearlTimer(Player player) {
        TimerManager.getInstance().getEnderPearlTimer().cancel(player);
    }

    @Override
    public String dynamicTimeLeft(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().getDynamicTimeLeft(player);
    }
}
