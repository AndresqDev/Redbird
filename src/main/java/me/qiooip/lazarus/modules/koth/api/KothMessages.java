package me.qiooip.lazarus.modules.koth.api;

import java.util.List;

public interface KothMessages {

    String kothPrefix();

    String kitPrefix();

    String prefix();

    String message(KothMessage message);

    List<String> startedLines();

    List<String> adminUsage();

    List<String> playerUsage();
}
