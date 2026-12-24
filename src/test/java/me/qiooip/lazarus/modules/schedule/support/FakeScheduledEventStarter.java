package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduledEventOutcome;
import me.qiooip.lazarus.modules.schedule.api.ScheduledEventStarter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FakeScheduledEventStarter implements ScheduledEventStarter {

    public final Set<String> koths = new HashSet<>();
    public final List<String> kothLookups = new ArrayList<>();
    public final List<StartCall> starts = new ArrayList<>();
    public ScheduledEventOutcome outcome = ScheduledEventOutcome.STARTED;
    public RuntimeException startFailure;

    @Override
    public boolean kothExists(String name) {
        this.kothLookups.add(name);
        for(String koth : this.koths) {
            if(koth.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ScheduledEventOutcome start(String eventName, int dtcCoreBreaks) {
        this.starts.add(new StartCall(eventName, dtcCoreBreaks));
        if(this.startFailure != null) {
            throw this.startFailure;
        }
        return this.outcome;
    }

    public static final class StartCall {

        public final String eventName;
        public final int dtcCoreBreaks;

        private StartCall(String eventName, int dtcCoreBreaks) {
            this.eventName = eventName;
            this.dtcCoreBreaks = dtcCoreBreaks;
        }
    }
}
