package me.qiooip.lazarus.modules.headdrop.support;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessage;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeHeadDropMessages implements HeadDropMessages {

    public final Map<HeadDropMessage, String> messages = new EnumMap<>(HeadDropMessage.class);

    public FakeHeadDropMessages() {
        for(HeadDropMessage message : HeadDropMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeHeadDropMessages put(HeadDropMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String message(HeadDropMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
