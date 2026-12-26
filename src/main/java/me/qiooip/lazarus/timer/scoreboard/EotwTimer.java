package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.EotwTimerCore;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;
import org.bukkit.command.CommandSender;

public class EotwTimer extends SystemTimer implements ScoreboardTimer {

    private final EotwTimerCore eotwCore;

    public EotwTimer(EotwTimerCore core) {
        super(core);
        this.eotwCore = core;
    }

    public void activate(CommandSender sender, int delay) {
        this.eotwCore.activateEotw(delay);
    }

    @Override
    public String getPlaceholder() {
        return this.eotwCore.placeholder();
    }

    @Override
    public String getScoreboardEntry() {
        return this.eotwCore.scoreboardEntry();
    }
}
