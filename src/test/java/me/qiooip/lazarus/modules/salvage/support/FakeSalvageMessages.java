package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSalvageMessages implements SalvageMessages {

    public String prefix = "P";
    public final Map<SalvageMessage, String> messages = new EnumMap<>(SalvageMessage.class);

    public FakeSalvageMessages() {
        for(SalvageMessage message : SalvageMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeSalvageMessages put(SalvageMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(SalvageMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
