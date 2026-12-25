package me.qiooip.lazarus.modules.blockedcommands.api;

import java.util.List;

public interface BlockedCommandsSettings {

    boolean disableColon();

    List<String> blockedCommands();
}
