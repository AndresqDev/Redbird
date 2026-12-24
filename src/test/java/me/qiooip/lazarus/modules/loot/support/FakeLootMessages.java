package me.qiooip.lazarus.modules.loot.support;

import me.qiooip.lazarus.modules.loot.api.LootMessage;
import me.qiooip.lazarus.modules.loot.api.LootMessages;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeLootMessages implements LootMessages {

    public String prefix = "";
    public List<String> playerUsage = new ArrayList<>();
    public List<String> adminUsage = new ArrayList<>();
    public final Map<LootMessage, String> messages = new EnumMap<>(LootMessage.class);

    public FakeLootMessages put(LootMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public List<String> playerUsage() {
        return this.playerUsage;
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }

    @Override
    public String message(LootMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
