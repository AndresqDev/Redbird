package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.HomeTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class HomeTimer extends PlayerTimer implements ScoreboardTimer {

    private final HomeTimerCore homeCore;

    public HomeTimer(HomeTimerCore core) {
        super(core);
        this.homeCore = core;
    }

    public void activate(Player player, int delay, Location location) {
        this.homeCore.activate(player, delay, location);
    }

    @Override
    public String getPlaceholder() {
        return this.homeCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.homeCore.scoreboardEntry(player);
    }
}
