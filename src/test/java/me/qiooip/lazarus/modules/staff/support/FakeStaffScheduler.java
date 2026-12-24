package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeStaffScheduler implements StaffScheduler {

    public final List<Runnable> syncTasks = new ArrayList<>();

    @Override
    public void runSync(Runnable runnable) {
        this.syncTasks.add(runnable);
    }

    public void runAll() {
        while(!this.syncTasks.isEmpty()) {
            this.syncTasks.remove(0).run();
        }
    }
}
