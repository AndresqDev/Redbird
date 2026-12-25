package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyNetherPortalTrapScheduler implements NetherPortalTrapScheduler {

    @Override
    public void sync(Runnable task) {
        Tasks.sync(task::run);
    }
}
