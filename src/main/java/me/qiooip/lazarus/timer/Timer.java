package me.qiooip.lazarus.timer;

import me.qiooip.lazarus.lunarclient.cooldown.CooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersCooldownType;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import me.qiooip.lazarus.modules.timers.engine.TimerCore;
import me.qiooip.lazarus.utils.StringUtils.FormatType;

import java.util.concurrent.ScheduledExecutorService;

public abstract class Timer {

    protected final TimerCore core;

    protected Timer(TimerCore core) {
        this.core = core;
    }

    public TimerCore core() {
        return this.core;
    }

    public String getName() {
        return this.core.name();
    }

    public ScheduledExecutorService getExecutor() {
        TimerManager manager = TimerManager.getInstance();
        return manager == null ? null : manager.getExecutor();
    }

    public int getDelay() {
        return this.core.delay();
    }

    public boolean isPersistable() {
        return this.core.persistable();
    }

    public FormatType getFormat() {
        return fromCoreFormat(this.core.format());
    }

    public void setFormat(FormatType format) {
        this.core.format(toCoreFormat(format));
    }

    public String getExpiryMessage() {
        return this.core.expiryMessage();
    }

    public void setExpiryMessage(String expiryMessage) {
        this.core.expiryMessage(expiryMessage);
    }

    public CooldownType getLunarCooldownType() {
        return fromCoreCooldown(this.core.lunarCooldownType());
    }

    public void setLunarCooldownType(CooldownType lunarCooldownType) {
        this.core.lunarCooldownType(toCoreCooldown(lunarCooldownType));
    }

    public abstract void disable();

    static TimersTimeFormat toCoreFormat(FormatType format) {
        if(format == null) return null;
        switch(format) {
            case MILLIS_TO_SECONDS: return TimersTimeFormat.MILLIS_TO_SECONDS;
            case MILLIS_TO_MINUTES: return TimersTimeFormat.MILLIS_TO_MINUTES;
            case MILLIS_TO_HOURS: return TimersTimeFormat.MILLIS_TO_HOURS;
            case SECONDS_TO_MINUTES: return TimersTimeFormat.SECONDS_TO_MINUTES;
            case SECONDS_TO_HOURS: return TimersTimeFormat.SECONDS_TO_HOURS;
            default: return null;
        }
    }

    static FormatType fromCoreFormat(TimersTimeFormat format) {
        if(format == null) return null;
        switch(format) {
            case MILLIS_TO_SECONDS: return FormatType.MILLIS_TO_SECONDS;
            case MILLIS_TO_MINUTES: return FormatType.MILLIS_TO_MINUTES;
            case MILLIS_TO_HOURS: return FormatType.MILLIS_TO_HOURS;
            case SECONDS_TO_MINUTES: return FormatType.SECONDS_TO_MINUTES;
            case SECONDS_TO_HOURS: return FormatType.SECONDS_TO_HOURS;
            default: return null;
        }
    }

    static TimersCooldownType toCoreCooldown(CooldownType type) {
        if(type == null) return null;
        switch(type) {
            case APPLE: return TimersCooldownType.APPLE;
            case COMBAT_TAG: return TimersCooldownType.COMBAT_TAG;
            case ENDERPEARL: return TimersCooldownType.ENDERPEARL;
            case HOME: return TimersCooldownType.HOME;
            case LOGOUT: return TimersCooldownType.LOGOUT;
            case STUCK: return TimersCooldownType.STUCK;
            default: return null;
        }
    }

    static CooldownType fromCoreCooldown(TimersCooldownType type) {
        if(type == null) return null;
        switch(type) {
            case APPLE: return CooldownType.APPLE;
            case COMBAT_TAG: return CooldownType.COMBAT_TAG;
            case ENDERPEARL: return CooldownType.ENDERPEARL;
            case HOME: return CooldownType.HOME;
            case LOGOUT: return CooldownType.LOGOUT;
            case STUCK: return CooldownType.STUCK;
            default: return null;
        }
    }
}
