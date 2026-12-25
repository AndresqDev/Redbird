package me.qiooip.lazarus.modules.disabledblocks.support;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessage;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeDisabledBlocksMessages implements DisabledBlocksMessages {

    public String prefix = "P";
    public final Map<DisabledBlocksMessage, String> messages = new EnumMap<>(DisabledBlocksMessage.class);

    public FakeDisabledBlocksMessages() {
        for(DisabledBlocksMessage message : DisabledBlocksMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeDisabledBlocksMessages put(DisabledBlocksMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(DisabledBlocksMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
