package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyClaimsScheduler implements ClaimsScheduler {

    @Override
    public void async(Runnable runnable) {
        Tasks.async(() -> runnable.run());
    }
}
