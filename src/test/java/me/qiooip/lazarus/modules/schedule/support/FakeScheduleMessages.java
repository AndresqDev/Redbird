package me.qiooip.lazarus.modules.schedule.support;

import me.qiooip.lazarus.modules.schedule.api.ScheduleMessage;
import me.qiooip.lazarus.modules.schedule.api.ScheduleMessages;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeScheduleMessages implements ScheduleMessages {

    public String prefix = "";
    public List<String> adminUsage = new ArrayList<>();
    public final Map<ScheduleMessage, String> messages = new EnumMap<>(ScheduleMessage.class);
    public final List<Broadcast> broadcasts = new ArrayList<>();

    public FakeScheduleMessages put(ScheduleMessage message, String value) {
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
    public String message(ScheduleMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public void broadcast(String message, String permission) {
        this.broadcasts.add(new Broadcast(message, permission));
    }

    public static final class Broadcast {

        public final String message;
        public final String permission;

        private Broadcast(String message, String permission) {
            this.message = message;
            this.permission = permission;
        }
    }
}
