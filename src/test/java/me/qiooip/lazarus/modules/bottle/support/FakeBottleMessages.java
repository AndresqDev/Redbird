package me.qiooip.lazarus.modules.bottle.support;

import me.qiooip.lazarus.modules.bottle.api.BottleMessage;
import me.qiooip.lazarus.modules.bottle.api.BottleMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeBottleMessages implements BottleMessages {

    public String prefix = "P";
    public final Map<BottleMessage, String> messages = new EnumMap<>(BottleMessage.class);

    public FakeBottleMessages() {
        for(BottleMessage message : BottleMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeBottleMessages put(BottleMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(BottleMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
