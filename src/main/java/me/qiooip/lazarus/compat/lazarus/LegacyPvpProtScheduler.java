package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyPvpProtScheduler implements PvpProtScheduler {

    @Override
    public void runSync(Runnable task) {
        Tasks.sync(task::run);
    }
}
