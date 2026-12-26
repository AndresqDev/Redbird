package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.SotwTimerCore;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;
import org.bukkit.entity.Player;

public class SotwTimer extends SystemTimer implements ScoreboardTimer {

    private final SotwTimerCore sotwCore;

    public SotwTimer(SotwTimerCore core) {
        super(core);
        this.sotwCore = core;
    }

    @Override
    public String getPlaceholder(Player player) {
        return this.sotwCore.placeholder(player);
    }

    @Override
    public String getScoreboardEntry(Player player) {
        return this.sotwCore.scoreboardEntry(player);
    }
}
