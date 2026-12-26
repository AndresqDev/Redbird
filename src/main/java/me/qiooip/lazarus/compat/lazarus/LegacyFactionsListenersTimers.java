package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyFactionsListenersTimers implements FactionsListenersTimers {

    @Override
    public boolean isPvpProtectionActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }

    @Override
    public void pausePvpProtection(Player player, boolean pause, Location location) {
        TimerManager.getInstance().getPvpProtTimer().pause(player, pause, location);
    }

    @Override
    public boolean isCombatTagActive(Player player) {
        return TimerManager.getInstance().getCombatTagTimer().isActive(player);
    }

    @Override
    public boolean isHomeTimerActive(Player player) {
        return TimerManager.getInstance().getHomeTimer().isActive(player);
    }

    @Override
    public void cancelHomeTimer(Player player) {
        TimerManager.getInstance().getHomeTimer().cancel(player);
    }

    @Override
    public boolean isStuckTimerActive(Player player) {
        return TimerManager.getInstance().getStuckTimer().isActive(player);
    }

    @Override
    public void cancelStuckTimer(Player player) {
        TimerManager.getInstance().getStuckTimer().cancel(player);
    }

    @Override
    public void cancelEnderPearlTimer(Player player) {
        TimerManager.getInstance().getEnderPearlTimer().cancel(player);
    }
}
