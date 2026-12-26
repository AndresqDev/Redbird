package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwTimers;
import me.qiooip.lazarus.timer.TimerManager;

public final class LegacySotwTimers implements SotwTimers {

    @Override
    public boolean isActive() {
        return TimerManager.getInstance().getSotwTimer().isActive();
    }

    @Override
    public void activate(int seconds) {
        TimerManager.getInstance().getSotwTimer().activate(seconds);
    }

    @Override
    public void cancel() {
        TimerManager.getInstance().getSotwTimer().cancel();
    }

    @Override
    public String dynamicTimeLeft() {
        return TimerManager.getInstance().getSotwTimer().getDynamicTimeLeft();
    }
}
