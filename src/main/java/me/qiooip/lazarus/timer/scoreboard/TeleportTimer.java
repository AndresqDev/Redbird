package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.TeleportTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.utils.Tasks.Callable;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class TeleportTimer extends PlayerTimer implements ScoreboardTimer {

    private final TeleportTimerCore teleportCore;

    public TeleportTimer(TeleportTimerCore core) {
        super(core);
        this.teleportCore = core;
    }

    public void activate(Player player, int delay, Location location) {
        this.teleportCore.activate(player, delay, location);
    }

    public void activate(Player player, int delay, Location location, Callable callable) {
        this.teleportCore.activate(player, delay, location, () -> callable.call());
    }

    @Override
    public String getPlaceholder() {
        return this.teleportCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.teleportCore.scoreboardEntry(player);
    }
}
