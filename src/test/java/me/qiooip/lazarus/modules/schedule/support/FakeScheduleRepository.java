package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;
import me.qiooip.lazarus.modules.schedule.storage.ScheduleRepository;

import java.util.ArrayList;
import java.util.List;

public final class FakeScheduleRepository implements ScheduleRepository {

    public final List<ScheduleEntry> loaded = new ArrayList<>();
    public final List<List<ScheduleEntry>> saved = new ArrayList<>();
    public int loadCalls;
    public RuntimeException loadFailure;
    public boolean returnNull;

    @Override
    public List<ScheduleEntry> load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        if(this.returnNull) {
            return null;
        }
        return copy(this.loaded);
    }

    @Override
    public void save(List<ScheduleEntry> schedules) {
        this.saved.add(copy(schedules));
    }

    private static List<ScheduleEntry> copy(List<ScheduleEntry> schedules) {
        List<ScheduleEntry> entries = new ArrayList<>();
        for(ScheduleEntry schedule : schedules) {
            entries.add(new ScheduleEntry(schedule.getId(), schedule.getName(), schedule.getTimeString(), schedule.getTime()));
        }
        return entries;
    }
}
