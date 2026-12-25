package me.qiooip.lazarus.modules.blockedcommands.support;

import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsMessages;

public final class FakeBlockedCommandsMessages implements BlockedCommandsMessages {

    public String prefix = "P";
    public String colonDisabled = "COLON";
    public String disabledCommand = "BLOCKED";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String colonDisabled() {
        return this.colonDisabled;
    }

    @Override
    public String disabledCommand() {
        return this.disabledCommand;
    }
}
