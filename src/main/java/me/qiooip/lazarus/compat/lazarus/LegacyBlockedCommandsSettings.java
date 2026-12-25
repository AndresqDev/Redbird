package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsSettings;

import java.util.List;

public final class LegacyBlockedCommandsSettings implements BlockedCommandsSettings {

    @Override
    public boolean disableColon() {
        return Config.BLOCKED_COMMANDS_DISABLE_COLON;
    }

    @Override
    public List<String> blockedCommands() {
        return Config.BLOCKED_COMMANDS;
    }
}
