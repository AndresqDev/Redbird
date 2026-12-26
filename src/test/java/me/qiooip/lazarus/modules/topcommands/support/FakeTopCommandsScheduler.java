package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeTopCommandsScheduler implements TopCommandsScheduler {

    public final List<Runnable> tasks = new ArrayList<>();
    public boolean immediate;
    public int calls;

    @Override
    public void async(Runnable task) {
        this.calls++;
        if(this.immediate) {
            task.run();
        } else {
            this.tasks.add(task);
        }
    }

    public void runNext() {
        Runnable task = this.tasks.remove(0);
        task.run();
    }

    public void runAll() {
        List<Runnable> pending = new ArrayList<>(this.tasks);
        this.tasks.clear();
        for(Runnable task : pending) {
            task.run();
        }
    }
}
