package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.eotw.api.EotwScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyEotwScheduler implements EotwScheduler {

    @Override
    public void runSync(Runnable action) {
        Tasks.sync(action::run);
    }
}
