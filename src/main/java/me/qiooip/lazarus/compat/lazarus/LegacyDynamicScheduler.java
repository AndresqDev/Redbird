package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyDynamicScheduler implements DynamicScheduler {

    @Override
    public void runSync(Runnable task) {
        Tasks.sync(task::run);
    }
}
