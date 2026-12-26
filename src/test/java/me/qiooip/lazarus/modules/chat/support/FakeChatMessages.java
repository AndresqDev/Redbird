package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatMessage;
import me.qiooip.lazarus.modules.chat.api.ChatMessages;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeChatMessages implements ChatMessages {

    public String prefix = "P";
    public final Map<ChatMessage, String> messages = new EnumMap<>(ChatMessage.class);
    public List<String> lffLines = new ArrayList<>();

    public FakeChatMessages() {
        for(ChatMessage message : ChatMessage.values()) {
            this.messages.put(message, message.name());
        }
        this.lffLines.add("line1 <player> <rankPrefix>");
        this.lffLines.add("line2 <player>");
    }

    public FakeChatMessages put(ChatMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(ChatMessage message) {
        return this.messages.get(message);
    }

    @Override
    public List<String> lffCommandMessage() {
        return this.lffLines;
    }
}
