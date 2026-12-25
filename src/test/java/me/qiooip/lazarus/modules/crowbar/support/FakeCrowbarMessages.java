package me.qiooip.lazarus.modules.crowbar.support;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeCrowbarMessages implements CrowbarMessages {

    public String prefix = "P";
    public String factionPrefix = "FP";
    public final Map<CrowbarMessage, String> messages = new EnumMap<>(CrowbarMessage.class);

    public FakeCrowbarMessages() {
        for(CrowbarMessage message : CrowbarMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeCrowbarMessages put(CrowbarMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    @Override
    public String message(CrowbarMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
