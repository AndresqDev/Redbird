package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessage;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeKillstreakMessages implements KillstreakMessages {

    public String prefix = "P";
    public final Map<KillstreakMessage, String> messages = new EnumMap<>(KillstreakMessage.class);

    public FakeKillstreakMessages() {
        for(KillstreakMessage message : KillstreakMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeKillstreakMessages put(KillstreakMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(KillstreakMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
