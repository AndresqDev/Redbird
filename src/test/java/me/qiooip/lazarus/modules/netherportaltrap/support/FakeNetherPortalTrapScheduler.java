package me.qiooip.lazarus.modules.netherportaltrap.support;

import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeNetherPortalTrapScheduler implements NetherPortalTrapScheduler {

    public final List<Runnable> tasks = new ArrayList<>();

    @Override
    public void sync(Runnable task) {
        this.tasks.add(task);
    }

    public void runAll() {
        List<Runnable> pending = new ArrayList<>(this.tasks);
        this.tasks.clear();
        for(Runnable task : pending) {
            task.run();
        }
    }
}
