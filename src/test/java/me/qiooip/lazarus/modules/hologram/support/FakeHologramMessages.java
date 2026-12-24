package me.qiooip.lazarus.modules.hologram.support;

import me.qiooip.lazarus.modules.hologram.api.HologramMessage;
import me.qiooip.lazarus.modules.hologram.api.HologramMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeHologramMessages implements HologramMessages {

    public String prefix = "P";
    public List<String> adminUsage = new ArrayList<>(Arrays.asList("A1", "A2"));
    public List<String> playerUsage = Collections.singletonList("PNOPERM");
    public final Map<HologramMessage, String> messages = new EnumMap<>(HologramMessage.class);

    public FakeHologramMessages put(HologramMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }

    @Override
    public List<String> playerUsage() {
        return this.playerUsage;
    }

    @Override
    public String message(HologramMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
