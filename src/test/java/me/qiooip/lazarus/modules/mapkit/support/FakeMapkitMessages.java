package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitMessage;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeMapkitMessages implements MapkitMessages {

    public String prefix = "P";
    public final Map<MapkitMessage, String> messages = new EnumMap<>(MapkitMessage.class);

    public FakeMapkitMessages() {
        for(MapkitMessage message : MapkitMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeMapkitMessages put(MapkitMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(MapkitMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
