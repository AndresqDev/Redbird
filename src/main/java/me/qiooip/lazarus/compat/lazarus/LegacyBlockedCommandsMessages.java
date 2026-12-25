package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsMessages;

public final class LegacyBlockedCommandsMessages implements BlockedCommandsMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String colonDisabled() {
        return Language.DISABLED_COMMANDS_COLON_DISABLED;
    }

    @Override
    public String disabledCommand() {
        return Language.DISABLED_COMMANDS_MESSAGE;
    }
}
