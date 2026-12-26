package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyFactionsListenersScheduler implements FactionsListenersScheduler {

    @Override
    public void sync(Runnable task) {
        Tasks.sync(task::run);
    }
}
