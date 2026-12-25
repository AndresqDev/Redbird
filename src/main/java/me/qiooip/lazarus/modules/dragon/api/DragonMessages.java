package me.qiooip.lazarus.modules.dragon.api;

import java.util.List;

public interface DragonMessages {

    String prefix();

    String message(DragonMessage message);

    List<String> infoLines();

    List<String> startedLines();

    List<String> endedLines();

    List<String> adminUsage();

    List<String> playerUsage();
}
