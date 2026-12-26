package me.qiooip.lazarus.timer.cooldown;

import me.qiooip.lazarus.modules.timers.engine.CooldownTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.utils.Tasks.Callable;
import org.bukkit.entity.Player;

public class CooldownTimer extends PlayerTimer {

    private final CooldownTimerCore cooldownCore;

    public CooldownTimer(CooldownTimerCore core) {
        super(core);
        this.cooldownCore = core;
    }

    public void activate(Player player, String cooldown, int delay, String message) {
        this.cooldownCore.activate(player, cooldown, delay, message);
    }

    public void activate(Player player, String cooldown, int delay, String message, Callable callable) {
        this.cooldownCore.activate(player, cooldown, delay, message, () -> callable.call());
    }

    public void cancel(Player player, String cooldown) {
        this.cooldownCore.cancel(player, cooldown);
    }

    public boolean isActive(Player player, String cooldown) {
        return this.cooldownCore.isActive(player, cooldown);
    }

    public long getCooldown(Player player, String cooldown) {
        return this.cooldownCore.getCooldown(player, cooldown);
    }

    public String getTimeLeft(Player player, String cooldown) {
        return this.cooldownCore.getTimeLeft(player, cooldown);
    }

    public String getDynamicTimeLeft(Player player, String cooldown) {
        return this.cooldownCore.getDynamicTimeLeft(player, cooldown);
    }
}
