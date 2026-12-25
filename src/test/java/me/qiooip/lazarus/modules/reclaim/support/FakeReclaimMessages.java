package me.qiooip.lazarus.modules.reclaim.support;

import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeReclaimMessages implements ReclaimMessages {

    public String prefix = "P";
    public final Map<ReclaimMessage, String> messages = new EnumMap<>(ReclaimMessage.class);

    public FakeReclaimMessages() {
        for(ReclaimMessage message : ReclaimMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeReclaimMessages put(ReclaimMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(ReclaimMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
