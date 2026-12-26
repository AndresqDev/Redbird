package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakePvpProtScheduler implements PvpProtScheduler {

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
