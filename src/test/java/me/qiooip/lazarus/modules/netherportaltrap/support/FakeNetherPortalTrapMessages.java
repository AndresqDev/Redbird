package me.qiooip.lazarus.modules.netherportaltrap.support;

import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessage;
import me.qiooip.lazarus.modules.netherportaltrap.api.NetherPortalTrapMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeNetherPortalTrapMessages implements NetherPortalTrapMessages {

    public String prefix = "P";
    public final Map<NetherPortalTrapMessage, String> messages = new EnumMap<>(NetherPortalTrapMessage.class);

    public FakeNetherPortalTrapMessages() {
        for(NetherPortalTrapMessage message : NetherPortalTrapMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakeNetherPortalTrapMessages put(NetherPortalTrapMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(NetherPortalTrapMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
