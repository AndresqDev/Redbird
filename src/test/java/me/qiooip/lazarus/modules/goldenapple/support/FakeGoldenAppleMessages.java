package me.qiooip.lazarus.modules.goldenapple.support;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessage;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeGoldenAppleMessages implements GoldenAppleMessages {

    public String prefix = "P";
    public final Map<GoldenAppleMessage, String> messages = new EnumMap<>(GoldenAppleMessage.class);

    public FakeGoldenAppleMessages() {
        for(GoldenAppleMessage message : GoldenAppleMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeGoldenAppleMessages put(GoldenAppleMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(GoldenAppleMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
