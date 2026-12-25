package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyPotionLimiterScheduler implements PotionLimiterScheduler {

    @Override
    public void runSync(Runnable action) {
        Tasks.sync(action::run);
    }
}
