package me.qiooip.lazarus.modules.schedule.api;

public final class ScheduledEvent {

    private final String eventName;
    private final long startTime;

    public ScheduledEvent(String eventName, long startTime) {
        this.eventName = eventName;
        this.startTime = startTime;
    }

    public String getEventName() {
        return this.eventName;
    }

    public long getStartTime() {
        return this.startTime;
    }
}
