package me.qiooip.lazarus.modules.border.support;

import me.qiooip.lazarus.modules.border.api.BorderMessage;
import me.qiooip.lazarus.modules.border.api.BorderMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeBorderMessages implements BorderMessages {

    public String prefix = "P";
    public final Map<BorderMessage, String> messages = new EnumMap<>(BorderMessage.class);

    public FakeBorderMessages() {
        for(BorderMessage message : BorderMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeBorderMessages put(BorderMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(BorderMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
