package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsAsync;

import java.util.ArrayList;
import java.util.List;

public final class FakeBaseCommandsAsync implements BaseCommandsAsync {

    public boolean runImmediately;
    public final List<Runnable> tasks = new ArrayList<>();

    @Override
    public void async(Runnable task) {
        if(this.runImmediately) {
            task.run();
            return;
        }
        this.tasks.add(task);
    }

    public void runAll() {
        for(Runnable task : new ArrayList<>(this.tasks)) {
            task.run();
        }
        this.tasks.clear();
    }
}
