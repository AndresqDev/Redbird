package me.qiooip.lazarus.modules.conquest.api;

import java.util.List;

public interface ConquestMessages {

    String prefix();

    String message(ConquestMessage message);

    List<String> startedLines();

    List<String> infoLines();

    List<String> adminUsage();

    List<String> playerUsage();
}
