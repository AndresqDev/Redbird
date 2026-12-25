package me.qiooip.lazarus.modules.king.api;

import java.util.List;

public interface KingMessages {

    String prefix();

    List<String> adminUsage();

    List<String> kingSlain();

    String message(KingMessage message);
}
