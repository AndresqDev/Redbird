package me.qiooip.lazarus.modules.logout.support;

import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.api.LogoutMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeLogoutMessages implements LogoutMessages {

    public String prefix = "P";
    public final Map<LogoutMessage, String> messages = new EnumMap<>(LogoutMessage.class);

    public FakeLogoutMessages() {
        for(LogoutMessage message : LogoutMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeLogoutMessages put(LogoutMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(LogoutMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
