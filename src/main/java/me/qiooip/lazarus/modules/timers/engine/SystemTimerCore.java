package me.qiooip.lazarus.modules.timers.engine;

import me.qiooip.lazarus.modules.timers.api.TimersBroadcasts;
import me.qiooip.lazarus.modules.timers.api.TimersEvents;
import me.qiooip.lazarus.modules.timers.api.TimersExecutor;
import me.qiooip.lazarus.modules.timers.api.TimersFile;
import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersPersistence;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;

import java.util.concurrent.TimeUnit;

public class SystemTimerCore extends TimerCore {

    protected final TimersExecutor executor;
    protected final TimersEvents events;
    protected final TimersFormatting formatting;
    protected final TimersPersistence persistence;
    protected final TimersBroadcasts broadcasts;
    protected TimersTask timer;

    public SystemTimerCore(
        TimersExecutor executor,
        TimersEvents events,
        TimersFormatting formatting,
        TimersPersistence persistence,
        TimersBroadcasts broadcasts,
        String name,
        int delay,
        boolean persistable
    ) {
        super(name, delay, persistable);
        this.executor = executor;
        this.events = events;
        this.formatting = formatting;
        this.persistence = persistence;
        this.broadcasts = broadcasts;
    }

    @Override
    public void disable() {
        this.saveTimer();
        this.cancel();
    }

    @Override
    public void loadTimer() {
        if(!this.persistable()) return;

        int time = this.persistence.file().getInt(this.name());
        if(time == 0) return;

        this.activate(time);
    }

    @Override
    public void saveTimer() {
        if(!this.persistable()) return;

        if(!this.isActive()) {
            this.persistence.file().set(this.name(), null);
            return;
        }

        this.persistence.file().set(this.name(), this.getCooldown(TimeUnit.SECONDS));
    }

    public void activate() {
        this.activate(this.delay());
    }

    public void activate(int delay) {
        if(delay <= 0) return;

        if(this.events.activate(null, this.name(), delay)) return;

        this.timer = this.scheduleExpiry(delay);
    }

    public void activate(int delay, Runnable callable) {
        if(delay <= 0) return;

        if(this.events.activate(null, this.name(), delay)) return;

        this.timer = this.scheduleExpiry(delay, callable);
    }

    public void cancel() {
        if(!this.isActive()) return;

        this.events.cancel(null, this.name());

        this.timer.cancel(true);
        this.timer = null;
    }

    public boolean isActive() {
        return this.timer != null;
    }

    public long getCooldown(TimeUnit timeUnit) {
        return this.timer != null ? this.timer.getDelay(timeUnit) : 0L;
    }

    public String getTimeLeft() {
        return this.formatting.formatTime(this.getCooldown(TimeUnit.MILLISECONDS), this.format());
    }

    public String getDynamicTimeLeft() {
        long remaining = this.getCooldown(TimeUnit.MILLISECONDS);

        if(remaining < 3600000L) {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_MINUTES);
        } else {
            return this.formatting.formatTime(remaining, TimersTimeFormat.MILLIS_TO_HOURS);
        }
    }

    protected TimersTask scheduleExpiry(int delay) {
        return this.executor.schedule(() -> {
            try {
                this.events.expire(null, this.name());

                this.timer = null;
                if(this.expiryMessage() != null) this.broadcasts.send(this.expiryMessage());
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }

    protected TimersTask scheduleExpiry(int delay, Runnable callable) {
        return this.executor.schedule(() -> {
            try {
                this.events.expire(null, this.name());

                this.timer = null;
                callable.run();
            } catch(Throwable t) {
                t.printStackTrace();
            }
        }, delay, TimeUnit.SECONDS);
    }
}
