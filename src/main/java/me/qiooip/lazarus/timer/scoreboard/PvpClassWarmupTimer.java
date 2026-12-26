package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersPvpClass;
import me.qiooip.lazarus.modules.timers.engine.PvpClassWarmupTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class PvpClassWarmupTimer extends PlayerTimer {

    private final PvpClassWarmupTimerCore warmupCore;

    public PvpClassWarmupTimer(PvpClassWarmupTimerCore core) {
        super(core);
        this.warmupCore = core;
    }

    public void activate(Player player, int delay, PvpClass pvpClass) {
        this.warmupCore.activateWarmup(player, delay, new LegacyTimersPvpClass(pvpClass));
    }

    public void activate(UUID uuid, int delay, PvpClass pvpClass) {
        this.warmupCore.activateWarmup(uuid, delay, new LegacyTimersPvpClass(pvpClass));
    }

    public void cancel(Player player, String pvpClassName) {
        this.warmupCore.cancelWarmup(player, pvpClassName);
    }

    public boolean isActive(Player player, String pvpClassName) {
        return this.warmupCore.isWarmupActive(player, pvpClassName);
    }

    public long getCooldown(Player player, String pvpClassName) {
        return this.warmupCore.getWarmupCooldown(player, pvpClassName);
    }

    public String getTimeLeft(Player player, String pvpClassName) {
        return this.warmupCore.getWarmupTimeLeft(player, pvpClassName);
    }

    public String getPlaceholder() {
        return this.warmupCore.placeholder();
    }

    public String getScoreboardEntry(Player player, String pvpClassName) {
        return this.warmupCore.scoreboardEntry(player, pvpClassName);
    }
}
