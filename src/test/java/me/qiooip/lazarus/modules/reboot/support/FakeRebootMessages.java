package me.qiooip.lazarus.modules.reboot.support;

import me.qiooip.lazarus.modules.reboot.api.RebootMessage;
import me.qiooip.lazarus.modules.reboot.api.RebootMessages;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeRebootMessages implements RebootMessages {

    public String prefix = "P";
    public final Map<RebootMessage, String> messages = new EnumMap<>(RebootMessage.class);
    public List<String> usage = Arrays.asList("usage-one", "usage-two");
    public List<String> broadcast = Arrays.asList("broadcast-one:<time>", "broadcast-two:<time>");
    public List<String> canceled = Arrays.asList("canceled-one", "canceled-two");
    public String kickMessage = "kick-reason";

    public FakeRebootMessages() {
        for(RebootMessage message : RebootMessage.values()) {
            this.messages.put(message, message.name());
        }
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(RebootMessage message) {
        return this.messages.get(message);
    }

    @Override
    public List<String> usage() {
        return this.usage;
    }

    @Override
    public List<String> broadcast() {
        return this.broadcast;
    }

    @Override
    public List<String> canceled() {
        return this.canceled;
    }

    @Override
    public String kickMessage() {
        return this.kickMessage;
    }
}
