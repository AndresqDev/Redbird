package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduleEvents;
import me.qiooip.lazarus.modules.schedule.domain.ScheduleEntry;

import java.util.ArrayList;
import java.util.List;

public final class FakeScheduleEvents implements ScheduleEvents {

    public final List<ScheduleEntry> created = new ArrayList<>();
    public final List<ScheduleEntry> deleted = new ArrayList<>();
    public final List<String> trace = new ArrayList<>();
    public int cleared;
    public int bindCalls;
    public int unbindCalls;
    public boolean failOnBind;
    public Runnable onScheduleChange;

    @Override
    public void fireCreate(ScheduleEntry entry) {
        this.created.add(entry);
        this.trace.add("create");
        this.notifyChange();
    }

    @Override
    public void fireDelete(ScheduleEntry entry) {
        this.deleted.add(entry);
        this.trace.add("delete");
        this.notifyChange();
    }

    @Override
    public void fireClear() {
        this.cleared++;
        this.trace.add("clear");
        this.notifyChange();
    }

    @Override
    public void bind(Runnable onScheduleChange) {
        this.bindCalls++;
        this.trace.add("bind");
        this.onScheduleChange = onScheduleChange;
        if(this.failOnBind) {
            throw new IllegalStateException("bind failed");
        }
    }

    @Override
    public void unbind() {
        this.unbindCalls++;
        this.trace.add("unbind");
        this.onScheduleChange = null;
    }

    private void notifyChange() {
        if(this.onScheduleChange != null) {
            this.onScheduleChange.run();
        }
    }
}
