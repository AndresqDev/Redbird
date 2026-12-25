package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.freeze.api.FreezeSettings;

import java.util.List;

public final class LegacyFreezeSettings implements FreezeSettings {

    @Override
    public int messageInterval() {
        return Config.FREEZE_MESSAGE_INTERVAL;
    }

    @Override
    public List<String> disabledCommands() {
        return Config.FREEZE_DISABLED_COMMANDS;
    }
}
