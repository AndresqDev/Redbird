package me.qiooip.lazarus.modules.loot.api;

import java.util.List;

public interface LootMessages {

    String prefix();

    List<String> playerUsage();

    List<String> adminUsage();

    String message(LootMessage message);
}
