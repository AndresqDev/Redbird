package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.LogoutTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class LogoutTimer extends PlayerTimer implements ScoreboardTimer {

    private final LogoutTimerCore logoutCore;

    public LogoutTimer(LogoutTimerCore core) {
        super(core);
        this.logoutCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.logoutCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.logoutCore.scoreboardEntry(player);
    }
}
