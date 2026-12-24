package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.staff.api.StaffMessage;
import me.qiooip.lazarus.modules.staff.api.StaffMessages;

import java.util.List;

public final class LegacyStaffMessages implements StaffMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(StaffMessage message) {
        switch(message) {
            case STAFF_MODE_ENABLED: return Language.STAFF_MODE_ENABLED;
            case STAFF_MODE_DISABLED: return Language.STAFF_MODE_DISABLED;
            case STAFF_MODE_ENABLED_OTHERS: return Language.STAFF_MODE_ENABLED_OTHERS;
            case STAFF_MODE_DISABLED_OTHERS: return Language.STAFF_MODE_DISABLED_OTHERS;
            case STAFF_MODE_RANDOM_TELEPORT_MESSAGE: return Language.STAFF_MODE_RANDOM_TELEPORT_MESSAGE;
            case STAFF_MODE_RANDOM_TELEPORT_NO_PLAYER_MESSAGE: return Language.STAFF_MODE_RANDOM_TELEPORT_NO_PLAYER_MESSAGE;
            case STAFF_MODE_INVENTORY_INSPECT_MESSAGE: return Language.STAFF_MODE_INVENTORY_INSPECT_MESSAGE;
            case STAFF_MODE_DAMAGE_DENY: return Language.STAFF_MODE_DAMAGE_DENY;
            case STAFF_MODE_PLACE_DENY: return Language.STAFF_MODE_PLACE_DENY;
            case STAFF_MODE_BREAK_DENY: return Language.STAFF_MODE_BREAK_DENY;
            case VANISH_ENABLED: return Language.VANISH_ENABLED;
            case VANISH_DISABLED: return Language.VANISH_DISABLED;
            case VANISH_ENABLED_OTHERS: return Language.VANISH_ENABLED_OTHERS;
            case VANISH_DISABLED_OTHERS: return Language.VANISH_DISABLED_OTHERS;
            case VANISH_ENABLED_STAFF_BROADCAST: return Language.VANISH_ENABLED_STAFF_BROADCAST;
            case VANISH_DISABLED_STAFF_BROADCAST: return Language.VANISH_DISABLED_STAFF_BROADCAST;
            case VANISH_BUILD_ENABLED: return Language.VANISH_BUILD_ENABLED;
            case VANISH_BUILD_DISABLED: return Language.VANISH_BUILD_DISABLED;
            case VANISH_CHEST_MESSAGE: return Language.VANISH_CHEST_MESSAGE;
            case VANISH_DAMAGE_DENY: return Language.VANISH_DAMAGE_DENY;
            case VANISH_INTERACT_DENY: return Language.VANISH_INTERACT_DENY;
            case VANISH_PLACE_DENY: return Language.VANISH_PLACE_DENY;
            case VANISH_BREAK_DENY: return Language.VANISH_BREAK_DENY;
            case STAFF_JOIN_MESSAGE_VANISHED: return Language.STAFF_JOIN_MESSAGE_VANISHED;
            case HIDE_STAFF_HIDDEN: return Language.HIDE_STAFF_HIDDEN;
            case HIDE_STAFF_SHOWN: return Language.HIDE_STAFF_SHOWN;
            case INVENTORY_INSPECT_USAGE: return Language.INVENTORY_INSPECT_USAGE;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            default: throw new IllegalArgumentException("Unknown staff message: " + message);
        }
    }

    @Override
    public List<String> listCommand() {
        return Language.LIST_COMMAND;
    }
}
