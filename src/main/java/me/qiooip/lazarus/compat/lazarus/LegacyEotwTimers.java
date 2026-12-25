package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.eotw.api.EotwTimers;
import me.qiooip.lazarus.timer.TimerManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class LegacyEotwTimers implements EotwTimers {

    @Override
    public boolean isEotwTimerActive() {
        return TimerManager.getInstance().getEotwTimer().isActive();
    }

    @Override
    public void activateEotwTimer(CommandSender sender, int delay) {
        TimerManager.getInstance().getEotwTimer().activate(sender, delay);
    }

    @Override
    public void cancelEotwTimer() {
        TimerManager.getInstance().getEotwTimer().cancel();
    }

    @Override
    public boolean isPvpProtectionActive(Player player) {
        return TimerManager.getInstance().getPvpProtTimer().isActive(player);
    }

    @Override
    public void cancelPvpProtection(Player player) {
        TimerManager.getInstance().getPvpProtTimer().cancel(player);
    }

    @Override
    public void cancelDtrRegen() {
        TimerManager.getInstance().getDtrRegenTimer().cancel();
    }

    @Override
    public void startDtrRegen() {
        TimerManager.getInstance().getDtrRegenTimer().startRegenTask();
    }
}
