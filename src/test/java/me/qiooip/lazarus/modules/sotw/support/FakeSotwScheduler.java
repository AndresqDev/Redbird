package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeSotwScheduler implements SotwScheduler {

    public final List<Runnable> tasks = new ArrayList<>();

    @Override
    public void runAsync(Runnable task) {
        this.tasks.add(task);
    }

    public void runAll() {
        for(Runnable task : new ArrayList<>(this.tasks)) {
            task.run();
        }
        this.tasks.clear();
    }
}
