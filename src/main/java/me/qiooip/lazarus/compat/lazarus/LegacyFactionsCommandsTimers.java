package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public final class LegacyFactionsCommandsTimers implements FactionsCommandsTimers {

    @Override
    public boolean isPvpProtectionActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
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
    public void activateHomeTimer(Player player, int delaySeconds, Location location) {
        TimerManager.getInstance().getHomeTimer().activate(player, delaySeconds, location);
    }

    @Override
    public boolean isStuckTimerActive(Player player) {
        return TimerManager.getInstance().getStuckTimer().isActive(player);
    }

    @Override
    public void activateStuckTimer(Player player, Location location) {
        TimerManager.getInstance().getStuckTimer().activate(player, location);
    }

    @Override
    public void cancelFactionFreeze(PlayerFaction faction) {
        TimerManager.getInstance().getFactionFreezeTimer().cancel(faction);
    }

    @Override
    public void activateFactionFreeze(PlayerFaction faction, int durationSeconds) {
        TimerManager.getInstance().getFactionFreezeTimer().activate(faction, durationSeconds);
    }

    @Override
    public void addDtrRegen(PlayerFaction faction, double dtr) {
        TimerManager.getInstance().getDtrRegenTimer().addFaction(faction, dtr);
    }
}
