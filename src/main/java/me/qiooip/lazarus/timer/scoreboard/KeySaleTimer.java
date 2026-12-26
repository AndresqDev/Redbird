package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.engine.KeySaleTimerCore;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;

public class KeySaleTimer extends SystemTimer implements ScoreboardTimer {

    private final KeySaleTimerCore keySaleCore;

    public KeySaleTimer(KeySaleTimerCore core) {
        super(core);
        this.keySaleCore = core;
    }

    @Override
    public String getPlaceholder() {
        return this.keySaleCore.placeholder();
    }

    @Override
    public String getScoreboardEntry() {
        return this.keySaleCore.scoreboardEntry();
    }
}
