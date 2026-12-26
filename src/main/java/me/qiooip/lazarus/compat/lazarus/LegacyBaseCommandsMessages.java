package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsMessages;

import java.util.List;

public final class LegacyBaseCommandsMessages implements BaseCommandsMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(BaseCommandMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case COMMANDS_PLAYER_NOT_FOUND: return Language.COMMANDS_PLAYER_NOT_FOUND;
            case COMMANDS_INVALID_NUMBER: return Language.COMMANDS_INVALID_NUMBER;
            case ITEMS_NOT_HOLDING: return Language.ITEMS_NOT_HOLDING;
            case ENTITIES_INVALID_ENTITY: return Language.ENTITIES_INVALID_ENTITY;
            case BACK_NO_LOCATION: return Language.BACK_NO_LOCATION;
            case BACK_TELEPORTED: return Language.BACK_TELEPORTED;
            case BROADCAST_PREFIX: return Language.BROADCAST_PREFIX;
            case BROADCAST_USAGE: return Language.BROADCAST_USAGE;
            case BROADCAST_RAW_USAGE: return Language.BROADCAST_RAW_USAGE;
            case CLEARINVENTORY_MESSAGE_SELF: return Language.CLEARINVENTORY_MESSAGE_SELF;
            case CLEARINVENTORY_MESSAGE_OTHERS: return Language.CLEARINVENTORY_MESSAGE_OTHERS;
            case COMBAT_TAG_ENDERCHEST_DENY: return Language.COMBAT_TAG_ENDERCHEST_DENY;
            case ENCHANT_USAGE: return Language.ENCHANT_USAGE;
            case ENCHANT_DOESNT_EXIST: return Language.ENCHANT_DOESNT_EXIST;
            case ENCHANT_NON_OP_LIMIT: return Language.ENCHANT_NON_OP_LIMIT;
            case ENCHANT_ENCHANTED: return Language.ENCHANT_ENCHANTED;
            case ENCHANT_ENCHANT_REMOVED: return Language.ENCHANT_ENCHANT_REMOVED;
            case EXPERIENCE_ADDED: return Language.EXPERIENCE_ADDED;
            case EXPERIENCE_REMOVED: return Language.EXPERIENCE_REMOVED;
            case EXPERIENCE_SET: return Language.EXPERIENCE_SET;
            case FEED_MESSAGE_SELF: return Language.FEED_MESSAGE_SELF;
            case FEED_MESSAGE_OTHERS: return Language.FEED_MESSAGE_OTHERS;
            case FLY_SELF_ENABLED: return Language.FLY_SELF_ENABLED;
            case FLY_SELF_DISABLED: return Language.FLY_SELF_DISABLED;
            case FLY_OTHERS_ENABLED: return Language.FLY_OTHERS_ENABLED;
            case FLY_OTHERS_DISABLED: return Language.FLY_OTHERS_DISABLED;
            case GAMEMODE_USAGE: return Language.GAMEMODE_USAGE;
            case GAMEMODE_INVALID_GAMEMODE: return Language.GAMEMODE_INVALID_GAMEMODE;
            case GAMEMODE_MESSAGE_SELF: return Language.GAMEMODE_MESSAGE_SELF;
            case GAMEMODE_MESSAGE_OTHERS: return Language.GAMEMODE_MESSAGE_OTHERS;
            case GIVE_USAGE: return Language.GIVE_USAGE;
            case GIVE_INVALID_ITEM: return Language.GIVE_INVALID_ITEM;
            case GIVE_INVENTORY_FULL: return Language.GIVE_INVENTORY_FULL;
            case GIVE_GIVEN_SENDER: return Language.GIVE_GIVEN_SENDER;
            case GIVE_GIVEN_OTHERS: return Language.GIVE_GIVEN_OTHERS;
            case GOD_SELF_ENABLED: return Language.GOD_SELF_ENABLED;
            case GOD_SELF_DISABLED: return Language.GOD_SELF_DISABLED;
            case GOD_OTHERS_ENABLED: return Language.GOD_OTHERS_ENABLED;
            case GOD_OTHERS_DISABLED: return Language.GOD_OTHERS_DISABLED;
            case HEAL_MESSAGE_SELF: return Language.HEAL_MESSAGE_SELF;
            case HEAL_MESSAGE_OTHERS: return Language.HEAL_MESSAGE_OTHERS;
            case IGNORE_USAGE: return Language.IGNORE_USAGE;
            case IGNORE_CANNOT_IGNORE_SELF: return Language.IGNORE_CANNOT_IGNORE_SELF;
            case IGNORE_ENABLED: return Language.IGNORE_ENABLED;
            case IGNORE_DISABLED: return Language.IGNORE_DISABLED;
            case ITEM_USAGE: return Language.ITEM_USAGE;
            case ITEM_INVALID_ITEM: return Language.ITEM_INVALID_ITEM;
            case ITEM_INVENTORY_FULL: return Language.ITEM_INVENTORY_FULL;
            case ITEM_RECEIVED: return Language.ITEM_RECEIVED;
            case KICKALL_USAGE: return Language.KICKALL_USAGE;
            case KICKALL_STAFF_MESSAGE: return Language.KICKALL_STAFF_MESSAGE;
            case KILLALL_USAGE: return Language.KILLALL_USAGE;
            case KILLALL_KILLED: return Language.KILLALL_KILLED;
            case KILLALL_COUNT: return Language.KILLALL_COUNT;
            case KILL_USAGE: return Language.KILL_USAGE;
            case KILL_MESSAGE_SELF: return Language.KILL_MESSAGE_SELF;
            case KILL_MESSAGE_OTHERS: return Language.KILL_MESSAGE_OTHERS;
            case MORE_COMMAND_MESSAGE: return Language.MORE_COMMAND_MESSAGE;
            case PING_MESSAGE_SELF: return Language.PING_MESSAGE_SELF;
            case PING_MESSAGE_OTHERS: return Language.PING_MESSAGE_OTHERS;
            case RENAME_USAGE: return Language.RENAME_USAGE;
            case RENAME_MAX_LENGTH_EXCEEDED: return Language.RENAME_MAX_LENGTH_EXCEEDED;
            case RENAME_BLACKLISTED_WORD: return Language.RENAME_BLACKLISTED_WORD;
            case RENAME_RENAMED: return Language.RENAME_RENAMED;
            case REPAIR_USAGE: return Language.REPAIR_USAGE;
            case REPAIR_NOT_REPAIRABLE: return Language.REPAIR_NOT_REPAIRABLE;
            case REPAIR_REPAIRED_ITEM: return Language.REPAIR_REPAIRED_ITEM;
            case REPAIR_REPAIRED_ALL: return Language.REPAIR_REPAIRED_ALL;
            case SEEN_USAGE: return Language.SEEN_USAGE;
            case SEEN_ONLINE: return Language.SEEN_ONLINE;
            case SEEN_MESSAGE: return Language.SEEN_MESSAGE;
            case SPAWNER_USAGE: return Language.SPAWNER_USAGE;
            case SPAWNER_MUST_LOOK_AT_SPAWNER: return Language.SPAWNER_MUST_LOOK_AT_SPAWNER;
            case SPAWNER_UPDATED_SPAWNER: return Language.SPAWNER_UPDATED_SPAWNER;
            case SPEED_USAGE: return Language.SPEED_USAGE;
            case SPEED_LIMIT_REACHED: return Language.SPEED_LIMIT_REACHED;
            case SPEED_SPEED_CHANGED: return Language.SPEED_SPEED_CHANGED;
            case TELEPORT_USAGE: return Language.TELEPORT_USAGE;
            case TELEPORT_MESSAGE: return Language.TELEPORT_MESSAGE;
            case TELEPORT_ALL_MESSAGE: return Language.TELEPORT_ALL_MESSAGE;
            case TELEPORT_HERE_USAGE: return Language.TELEPORT_HERE_USAGE;
            case TELEPORT_HERE_MESSAGE: return Language.TELEPORT_HERE_MESSAGE;
            case TELEPORT_POSITION_USAGE: return Language.TELEPORT_POSITION_USAGE;
            case TELEPORT_POSITION_MESSAGE: return Language.TELEPORT_POSITION_MESSAGE;
            case TIME_MESSAGE_DAY: return Language.TIME_MESSAGE_DAY;
            case TIME_MESSAGE_NIGHT: return Language.TIME_MESSAGE_NIGHT;
            case TOP_COMMAND_MESSAGE: return Language.TOP_COMMAND_MESSAGE;
            case WORLD_COMMAND_USAGE: return Language.WORLD_COMMAND_USAGE;
            case WORLD_DOESNT_EXIST: return Language.WORLD_DOESNT_EXIST;
            default: throw new IllegalArgumentException("Unknown base command message: " + message);
        }
    }

    @Override
    public List<String> experienceUsage() {
        return Language.EXPERIENCE_USAGE;
    }
}
