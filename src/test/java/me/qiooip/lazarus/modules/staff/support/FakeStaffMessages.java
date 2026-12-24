package me.qiooip.lazarus.modules.staff.support;

import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeStaffMessages implements StaffMessages {

    public String prefix = "P";
    public List<String> listCommand = new ArrayList<>(Arrays.asList("L1 <online> <max>", "L2 <staffonline>"));
    public final Map<StaffMessage, String> messages = new EnumMap<>(StaffMessage.class);

    public FakeStaffMessages() {
        this.put(StaffMessage.STAFF_MODE_ENABLED_OTHERS, "ENABLED_OTHERS <player> <target>");
        this.put(StaffMessage.STAFF_MODE_DISABLED_OTHERS, "DISABLED_OTHERS <player> <target>");
        this.put(StaffMessage.STAFF_MODE_RANDOM_TELEPORT_MESSAGE, "RTP <player>");
        this.put(StaffMessage.STAFF_MODE_INVENTORY_INSPECT_MESSAGE, "INSPECT <player>");
        this.put(StaffMessage.VANISH_ENABLED_OTHERS, "ENABLED_OTHERS <player> <target>");
        this.put(StaffMessage.VANISH_DISABLED_OTHERS, "DISABLED_OTHERS <player> <target>");
        this.put(StaffMessage.VANISH_ENABLED_STAFF_BROADCAST, "VANISH_ON <player>");
        this.put(StaffMessage.VANISH_DISABLED_STAFF_BROADCAST, "VANISH_OFF <player>");
        this.put(StaffMessage.STAFF_JOIN_MESSAGE_VANISHED, "JOIN_VANISHED <player>");
        this.put(StaffMessage.COMMANDS_PLAYER_NOT_ONLINE, "NOT_ONLINE <player>");
    }

    public FakeStaffMessages put(StaffMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(StaffMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> listCommand() {
        return this.listCommand;
    }
}
