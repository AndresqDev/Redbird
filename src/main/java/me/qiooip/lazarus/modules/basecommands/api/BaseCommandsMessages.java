package me.qiooip.lazarus.modules.basecommands.api;

import java.util.List;

public interface BaseCommandsMessages {

    String prefix();

    String message(BaseCommandMessage message);

    List<String> experienceUsage();
}
