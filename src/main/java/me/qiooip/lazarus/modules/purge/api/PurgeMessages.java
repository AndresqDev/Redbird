package me.qiooip.lazarus.modules.purge.api;

import java.util.List;

public interface PurgeMessages {

    String prefix();

    String kitPrefix();

    String message(PurgeMessage message);

    List<String> commandUsage();
}
