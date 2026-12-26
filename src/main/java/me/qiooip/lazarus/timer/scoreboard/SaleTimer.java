package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.SaleTimerCore;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;

public class SaleTimer extends SystemTimer implements ScoreboardTimer {

    private final SaleTimerCore saleCore;

    public SaleTimer(SaleTimerCore core) {
        super(core);
        this.saleCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.saleCore.placeholder();
    }

    @Override
    public String getScoreboardEntry() {
        return this.saleCore.scoreboardEntry();
    }
}
