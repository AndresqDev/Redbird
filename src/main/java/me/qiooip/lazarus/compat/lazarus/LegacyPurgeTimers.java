package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.purge.api.PurgeTimers;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer;
import me.qiooip.lazarus.timer.scoreboard.PurgeTimer.PurgeTimerType;

public final class LegacyPurgeTimers implements PurgeTimers {

    @Override
    public boolean isPurgeActive() {
        return this.timer().isActive(PurgeTimerType.PURGE_TIMER);
    }

    @Override
    public boolean isPreTaskOrActive() {
        return this.timer().isActive();
    }

    @Override
    public void activateInitialDelay(int delay, int purgeDuration) {
        this.timer().activate(PurgeTimerType.INITIAL_DELAY, delay, purgeDuration);
    }

    @Override
    public void activatePurge(int delay) {
        this.timer().activate(PurgeTimerType.PURGE_TIMER, delay, -1);
    }

    @Override
    public void cancel() {
        this.timer().cancel();
    }

    private PurgeTimer timer() {
        return TimerManager.getInstance().getPurgeTimer();
    }
}
