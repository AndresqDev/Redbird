package me.qiooip.lazarus.modules.kits.api;

import java.util.List;

public interface KitMessages {

    String kitPrefix();

    String prefix();

    List<String> playerUsage();

    List<String> adminUsage();

    String message(KitMessage message);
}
