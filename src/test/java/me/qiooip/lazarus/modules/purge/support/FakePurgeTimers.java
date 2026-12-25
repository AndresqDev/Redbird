package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeTimers;

public final class FakePurgeTimers implements PurgeTimers {

    public boolean purgeActive;
    public boolean preTaskOrActive;
    public int purgeActiveChecks;
    public int preTaskChecks;
    public int activateInitialDelayCalls;
    public int activatePurgeCalls;
    public int cancelCalls;
    public int initialDelay;
    public int initialPurgeDuration;
    public int purgeDelay;

    @Override
    public boolean isPurgeActive() {
        this.purgeActiveChecks++;
        return this.purgeActive;
    }

    @Override
    public boolean isPreTaskOrActive() {
        this.preTaskChecks++;
        return this.preTaskOrActive;
    }

    @Override
    public void activateInitialDelay(int delay, int purgeDuration) {
        this.activateInitialDelayCalls++;
        this.initialDelay = delay;
        this.initialPurgeDuration = purgeDuration;
    }

    @Override
    public void activatePurge(int delay) {
        this.activatePurgeCalls++;
        this.purgeDelay = delay;
    }

    @Override
    public void cancel() {
        this.cancelCalls++;
    }
}
