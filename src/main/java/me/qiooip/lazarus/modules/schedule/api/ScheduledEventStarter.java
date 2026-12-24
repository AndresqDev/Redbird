package me.qiooip.lazarus.modules.schedule.api;

public interface ScheduledEventStarter {

    boolean kothExists(String name);

    ScheduledEventOutcome start(String eventName, int dtcCoreBreaks);
}
