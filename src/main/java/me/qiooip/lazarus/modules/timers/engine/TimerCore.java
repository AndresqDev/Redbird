package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;

public abstract class TimerCore {

    private final String name;
    private final int delay;
    private final boolean persistable;
    private TimersTimeFormat format;
    private String expiryMessage;
    private TimersCooldownType lunarCooldownType;

    protected TimerCore(String name, int delay, boolean persistable) {
        this.name = name;
        this.delay = delay;
        this.persistable = persistable;
    }

    public String name() {
        return this.name;
    }

    public int delay() {
        return this.delay;
    }

    public boolean persistable() {
        return this.persistable;
    }

    public TimersTimeFormat format() {
        return this.format;
    }

    public void format(TimersTimeFormat format) {
        this.format = format;
    }

    public String expiryMessage() {
        return this.expiryMessage;
    }

    public void expiryMessage(String expiryMessage) {
        this.expiryMessage = expiryMessage;
    }

    public TimersCooldownType lunarCooldownType() {
        return this.lunarCooldownType;
    }

    public void lunarCooldownType(TimersCooldownType lunarCooldownType) {
        this.lunarCooldownType = lunarCooldownType;
    }

    public void loadTimer() {
    }

    public void saveTimer() {
    }

    public abstract void disable();
}
