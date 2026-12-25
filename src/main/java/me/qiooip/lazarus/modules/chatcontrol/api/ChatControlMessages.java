package me.qiooip.lazarus.modules.chatcontrol.api;

import java.util.List;

public interface ChatControlMessages {

    String prefix();

    String message(ChatControlMessage message);

    List<String> usageLines();
}
