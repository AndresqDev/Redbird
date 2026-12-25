package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeMessage;
import me.qiooip.lazarus.modules.purge.api.PurgeMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakePurgeMessages implements PurgeMessages {

    public String prefix = "P";
    public String kitPrefix = "K";
    public List<String> usage = new ArrayList<>(Arrays.asList("U1", "U2"));
    public final Map<PurgeMessage, String> messages = new EnumMap<>(PurgeMessage.class);

    public FakePurgeMessages() {
        for(PurgeMessage message : PurgeMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    public FakePurgeMessages put(PurgeMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String kitPrefix() {
        return this.kitPrefix;
    }

    @Override
    public String message(PurgeMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> commandUsage() {
        return this.usage;
    }
}
