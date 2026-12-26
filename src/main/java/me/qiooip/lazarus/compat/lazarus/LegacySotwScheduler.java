package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacySotwScheduler implements SotwScheduler {

    @Override
    public void runAsync(Runnable task) {
        Tasks.async(task::run);
    }
}
