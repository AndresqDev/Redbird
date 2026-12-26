package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicScheduler implements DynamicScheduler {

    public final List<Runnable> tasks = new ArrayList<>();

    @Override
    public void runSync(Runnable task) {
        this.tasks.add(task);
    }

    public void runAll() {
        for(Runnable task : new ArrayList<>(this.tasks)) {
            task.run();
        }
        this.tasks.clear();
    }
}
