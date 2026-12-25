package me.qiooip.lazarus.modules.chatcontrol.support;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessage;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeChatControlMessages implements ChatControlMessages {

    public String prefix = "P";
    public final Map<ChatControlMessage, String> messages = new EnumMap<>(ChatControlMessage.class);
    public List<String> usageLines = new ArrayList<>(Arrays.asList("U1", "U2"));

    public FakeChatControlMessages() {
        this.put(ChatControlMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(ChatControlMessage.COMMANDS_INVALID_DURATION, "INVALID_DURATION");
        this.put(ChatControlMessage.CHAT_MUTED, "MUTED <player>");
        this.put(ChatControlMessage.CHAT_UNMUTED, "UNMUTED <player>");
        this.put(ChatControlMessage.CHAT_DELAY_BROADCAST, "DELAY <delay>");
        this.put(ChatControlMessage.CHAT_CLEAR_BROADCAST, "CLEAR <player>");
        this.put(ChatControlMessage.CHAT_EVENT_MUTED_MESSAGE, "EVENT_MUTED");
        this.put(ChatControlMessage.CHAT_COOLDOWN_MESSAGE, "COOLDOWN <seconds>");
        this.put(ChatControlMessage.CHAT_FOUNDORE_ENABLED, "FOUNDORE_ON");
        this.put(ChatControlMessage.CHAT_FOUNDORE_DISABLED, "FOUNDORE_OFF");
    }

    public FakeChatControlMessages put(ChatControlMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(ChatControlMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> usageLines() {
        return this.usageLines;
    }
}
