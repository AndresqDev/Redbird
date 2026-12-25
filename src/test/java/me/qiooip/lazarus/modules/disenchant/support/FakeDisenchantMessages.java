package me.qiooip.lazarus.modules.disenchant.support;

import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessage;
import me.qiooip.lazarus.modules.disenchant.api.DisenchantMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeDisenchantMessages implements DisenchantMessages {

    public String prefix = "P";
    public final Map<DisenchantMessage, String> messages = new EnumMap<>(DisenchantMessage.class);

    public FakeDisenchantMessages() {
        for(DisenchantMessage message : DisenchantMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeDisenchantMessages put(DisenchantMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(DisenchantMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
