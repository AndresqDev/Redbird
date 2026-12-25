package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.RestoreScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeRestoreScheduler implements RestoreScheduler {

    public final List<Runnable> syncTasks = new ArrayList<>();

    @Override
    public void runSync(Runnable task) {
        this.syncTasks.add(task);
    }

    public void runAll() {
        while(!this.syncTasks.isEmpty()) {
            this.syncTasks.remove(0).run();
        }
    }
}
