package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.event.TimerActivateEvent;
import me.qiooip.lazarus.timer.event.TimerCancelEvent;
import me.qiooip.lazarus.timer.event.TimerExpireEvent;

import java.util.UUID;

public final class LegacyTimersEvents implements TimersEvents {

    @Override
    public boolean activate(UUID uuid, String timerName, int delay) {
        TimerActivateEvent event = new TimerActivateEvent(uuid, this.timer(timerName), delay);
        return event.isCancelled();
    }

    @Override
    public void cancel(UUID uuid, String timerName) {
        new TimerCancelEvent(uuid, this.timer(timerName));
    }

    @Override
    public void expire(UUID uuid, String timerName) {
        new TimerExpireEvent(uuid, this.timer(timerName));
    }

    private Timer timer(String timerName) {
        TimerManager manager = TimerManager.getInstance();
        return manager == null ? null : manager.getTimerByName(timerName);
    }
}
