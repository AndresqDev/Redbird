package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsScheduler;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyTopCommandsScheduler implements TopCommandsScheduler {

    @Override
    public void async(Runnable task) {
        Tasks.async(task::run);
    }
}
