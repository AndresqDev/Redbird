package me.qiooip.lazarus.modules.settings.support;

import me.qiooip.lazarus.modules.settings.api.SettingsMessage;
import me.qiooip.lazarus.modules.settings.api.SettingsMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeSettingsMessages implements SettingsMessages {

    public String prefix = "P";
    public final Map<SettingsMessage, String> messages = new EnumMap<>(SettingsMessage.class);

    public FakeSettingsMessages() {
        for(SettingsMessage message : SettingsMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeSettingsMessages put(SettingsMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(SettingsMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
