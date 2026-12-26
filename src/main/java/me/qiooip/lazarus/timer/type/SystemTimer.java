package me.qiooip.lazarus.timer.type;

import me.qiooip.lazarus.modules.timers.engine.SystemTimerCore;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.utils.Tasks.Callable;

import java.util.concurrent.TimeUnit;

public class SystemTimer extends Timer {

    protected final SystemTimerCore systemCore;

    public SystemTimer(SystemTimerCore core) {
        super(core);
        this.systemCore = core;
    }

    @Override
    public void disable() {
        this.systemCore.disable();
    }

    protected void loadTimer() {
        this.systemCore.loadTimer();
    }

    public void saveTimer() {
        this.systemCore.saveTimer();
    }

    public void activate() {
        this.systemCore.activate();
    }

    public void activate(int delay) {
        this.systemCore.activate(delay);
    }

    public void activate(int delay, Callable callable) {
        this.systemCore.activate(delay, wrap(callable));
    }

    public void cancel() {
        this.systemCore.cancel();
    }

    public boolean isActive() {
        return this.systemCore.isActive();
    }

    public long getCooldown(TimeUnit timeUnit) {
        return this.systemCore.getCooldown(timeUnit);
    }

    public String getTimeLeft() {
        return this.systemCore.getTimeLeft();
    }

    public String getDynamicTimeLeft() {
        return this.systemCore.getDynamicTimeLeft();
    }

    private static Runnable wrap(Callable callable) {
        return () -> callable.call();
    }
}
