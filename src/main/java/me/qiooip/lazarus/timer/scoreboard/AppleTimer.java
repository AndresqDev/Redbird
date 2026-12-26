package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.AppleTimerCore;
import me.qiooip.lazarus.timer.type.PlayerTimer;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import org.bukkit.entity.Player;

public class AppleTimer extends PlayerTimer implements ScoreboardTimer {

    private final AppleTimerCore appleCore;

    public AppleTimer(AppleTimerCore core) {
        super(core);
        this.appleCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.appleCore.placeholder();
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.appleCore.scoreboardEntry(player);
    }
}
