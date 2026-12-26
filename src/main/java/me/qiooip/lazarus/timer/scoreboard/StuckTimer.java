package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.StuckTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class StuckTimer extends PlayerTimer implements ScoreboardTimer {

    private final StuckTimerCore stuckCore;

    public StuckTimer(StuckTimerCore core) {
        super(core);
        this.stuckCore = core;
    }

    public void activate(Player player, Location location) {
        this.stuckCore.activate(player, location);
    }

    @Override
    public String getPlaceholder() {
        return this.stuckCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.stuckCore.scoreboardEntry(player);
    }
}
