package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsAsync;
import me.qiooip.lazarus.utils.Tasks;

public final class LegacyFactionsCommandsAsync implements FactionsCommandsAsync {

    @Override
    public void async(Runnable task) {
        Tasks.async(task::run);
    }
}
