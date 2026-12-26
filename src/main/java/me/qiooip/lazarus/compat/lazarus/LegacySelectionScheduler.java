package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.SelectionScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacySelectionScheduler implements SelectionScheduler {

    @Override
    public void sync(Runnable runnable) {
        Tasks.sync(() -> runnable.run());
    }

    @Override
    public void async(Runnable runnable) {
        Tasks.async(() -> runnable.run());
    }
}
