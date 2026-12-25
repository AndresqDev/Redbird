package me.qiooip.lazarus.modules.blockedcommands.support;

import me.qiooip.lazarus.modules.blockedcommands.api.BlockedCommandsSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeBlockedCommandsSettings implements BlockedCommandsSettings {

    public boolean disableColon = true;
    public List<String> blockedCommands = new ArrayList<>(Arrays.asList("/op", "/reload"));

    @Override
    public boolean disableColon() {
        return this.disableColon;
    }

    @Override
    public List<String> blockedCommands() {
        return this.blockedCommands;
    }
}
