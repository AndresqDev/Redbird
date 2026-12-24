package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.EconomyMessage;
import me.qiooip.lazarus.modules.economy.api.EconomyMessages;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeEconomyMessages implements EconomyMessages {

    private String prefix = "";
    private final Map<EconomyMessage, String> messages = new EnumMap<>(EconomyMessage.class);
    private List<String> adminUsage = new ArrayList<>();

    public void prefix(String prefix) {
        this.prefix = prefix;
    }

    public void put(EconomyMessage message, String value) {
        this.messages.put(message, value);
    }

    public void adminUsage(List<String> adminUsage) {
        this.adminUsage = adminUsage;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(EconomyMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> adminUsage() {
        return this.adminUsage;
    }
}
