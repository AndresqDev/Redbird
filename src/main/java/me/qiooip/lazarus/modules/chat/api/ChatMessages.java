package me.qiooip.lazarus.modules.chat.api;

import java.util.List;

public interface ChatMessages {

    String prefix();

    String message(ChatMessage message);

    List<String> lffCommandMessage();
}
