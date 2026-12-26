package me.qiooip.lazarus.timer.scoreboard;

import me.qiooip.lazarus.modules.timers.api.TimersPurgeType;
import me.qiooip.lazarus.modules.timers.engine.PurgeTimerCore;
import me.qiooip.lazarus.timer.type.ScoreboardTimer;
import me.qiooip.lazarus.timer.type.SystemTimer;

public class PurgeTimer extends SystemTimer implements ScoreboardTimer {

    private final PurgeTimerCore purgeCore;

    public PurgeTimer(PurgeTimerCore core) {
        super(core);
        this.purgeCore = core;
    }

    public void activate(PurgeTimerType type, int delay, int purgeDuration) {
        this.purgeCore.activatePurge(this.coreType(type), delay, purgeDuration);
    }

    public boolean isActive(PurgeTimerType type) {
        return this.purgeCore.isPurgeActive(this.coreType(type));
    }

    private TimersPurgeType coreType(PurgeTimerType type) {
        if(type == null) return null;
        return type == PurgeTimerType.PURGE_TIMER
            ? TimersPurgeType.PURGE_TIMER : TimersPurgeType.INITIAL_DELAY;
    }

    @Override
    public String getPlaceholder() {
        return this.purgeCore.placeholder();
    }

    @Override
    public String getScoreboardEntry() {
        return this.purgeCore.scoreboardEntry();
    }

    public enum PurgeTimerType {
        INITIAL_DELAY, PURGE_TIMER
    }
}
