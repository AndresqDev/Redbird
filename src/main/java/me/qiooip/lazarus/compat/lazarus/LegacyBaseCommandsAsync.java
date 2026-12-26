package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsAsync;
import me.qiooip.lazarus.utils.Tasks;

import java.util.function.Consumer;

public final class LegacyBaseCommandsAsync implements BaseCommandsAsync {

    private final Consumer<Runnable> scheduler;

    public LegacyBaseCommandsAsync() {
        this(task -> Tasks.async(task::run));
    }

    public LegacyBaseCommandsAsync(Consumer<Runnable> scheduler) {
        this.scheduler = scheduler;
    }

    @Override
    public void async(Runnable task) {
        this.scheduler.accept(task);
    }
}
