package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.Cancellable;
import me.qiooip.lazarus.modules.economy.api.SignShopScheduler;

import java.util.ArrayList;
import java.util.List;

public final class FakeSignShopScheduler implements SignShopScheduler {

    private final List<Task> tasks = new ArrayList<>();

    @Override
    public Cancellable schedule(Runnable runnable, long delayTicks) {
        Task task = new Task(runnable, delayTicks);
        this.tasks.add(task);
        return task;
    }

    public List<Task> tasks() {
        return this.tasks;
    }

    public Task task(int index) {
        return this.tasks.get(index);
    }

    public Task lastTask() {
        return this.tasks.get(this.tasks.size() - 1);
    }

    public static final class Task implements Cancellable {

        private final Runnable runnable;
        private final long delayTicks;
        private int cancelCalls;

        private Task(Runnable runnable, long delayTicks) {
            this.runnable = runnable;
            this.delayTicks = delayTicks;
        }

        public long delayTicks() {
            return this.delayTicks;
        }

        public int cancelCalls() {
            return this.cancelCalls;
        }

        public void run() {
            this.runnable.run();
        }

        @Override
        public void cancel() {
            this.cancelCalls++;
        }
    }
}
