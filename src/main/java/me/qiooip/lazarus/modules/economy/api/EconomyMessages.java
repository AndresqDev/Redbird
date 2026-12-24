package me.qiooip.lazarus.modules.economy.api;

import java.util.List;

public interface EconomyMessages {

    String prefix();

    String message(EconomyMessage message);

    List<String> adminUsage();
}
