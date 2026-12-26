package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandMessage;
import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsMessages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeBaseCommandsMessages implements BaseCommandsMessages {

    public String prefix = "P";
    public final Map<BaseCommandMessage, String> messages = new EnumMap<>(BaseCommandMessage.class);
    public List<String> experienceUsage = new ArrayList<>(Arrays.asList("EU1", "EU2"));

    public FakeBaseCommandsMessages() {
        this.put(BaseCommandMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(BaseCommandMessage.COMMANDS_PLAYER_NOT_ONLINE, "NOT_ONLINE <player>");
        this.put(BaseCommandMessage.COMMANDS_PLAYER_NOT_FOUND, "NOT_FOUND <player>");
        this.put(BaseCommandMessage.ENTITIES_INVALID_ENTITY, "BAD_ENTITY <type>");
        this.put(BaseCommandMessage.CLEARINVENTORY_MESSAGE_OTHERS, "CLEAR_OTHERS <player>");
        this.put(BaseCommandMessage.ENCHANT_DOESNT_EXIST, "ENCHANT_MISSING <name>");
        this.put(BaseCommandMessage.ENCHANT_ENCHANTED, "ENCHANTED <item>");
        this.put(BaseCommandMessage.ENCHANT_ENCHANT_REMOVED, "REMOVED <item> <enchantment>");
        this.put(BaseCommandMessage.EXPERIENCE_ADDED, "EXP_ADDED <player> <level>");
        this.put(BaseCommandMessage.EXPERIENCE_REMOVED, "EXP_REMOVED <player> <level>");
        this.put(BaseCommandMessage.EXPERIENCE_SET, "EXP_SET <player> <level>");
        this.put(BaseCommandMessage.FEED_MESSAGE_OTHERS, "FEED_OTHERS <player>");
        this.put(BaseCommandMessage.FLY_OTHERS_ENABLED, "FLY_OTHERS_ON <player>");
        this.put(BaseCommandMessage.FLY_OTHERS_DISABLED, "FLY_OTHERS_OFF <player>");
        this.put(BaseCommandMessage.GAMEMODE_MESSAGE_SELF, "GM_SELF <gamemode>");
        this.put(BaseCommandMessage.GAMEMODE_MESSAGE_OTHERS, "GM_OTHERS <player> <gamemode>");
        this.put(BaseCommandMessage.GIVE_INVALID_ITEM, "GIVE_INVALID <item>");
        this.put(BaseCommandMessage.GIVE_INVENTORY_FULL, "GIVE_FULL <player>");
        this.put(BaseCommandMessage.GIVE_GIVEN_SENDER, "GIVE_SENDER <player> <item> <amount>");
        this.put(BaseCommandMessage.GIVE_GIVEN_OTHERS, "GIVE_OTHERS <player> <item> <amount>");
        this.put(BaseCommandMessage.GOD_OTHERS_ENABLED, "GOD_OTHERS_ON <player>");
        this.put(BaseCommandMessage.GOD_OTHERS_DISABLED, "GOD_OTHERS_OFF <player>");
        this.put(BaseCommandMessage.HEAL_MESSAGE_OTHERS, "HEAL_OTHERS <player>");
        this.put(BaseCommandMessage.IGNORE_ENABLED, "IGNORE_ON <player>");
        this.put(BaseCommandMessage.IGNORE_DISABLED, "IGNORE_OFF <player>");
        this.put(BaseCommandMessage.ITEM_INVALID_ITEM, "ITEM_INVALID <item>");
        this.put(BaseCommandMessage.ITEM_RECEIVED, "ITEM_RECEIVED <item> <amount>");
        this.put(BaseCommandMessage.KICKALL_STAFF_MESSAGE, "KICKALL_STAFF <player> <reason>");
        this.put(BaseCommandMessage.KILLALL_KILLED, "KILLALL_KILLED <type>");
        this.put(BaseCommandMessage.KILLALL_COUNT, "KILLALL_COUNT <amount>");
        this.put(BaseCommandMessage.KILL_MESSAGE_SELF, "KILL_SELF <player>");
        this.put(BaseCommandMessage.KILL_MESSAGE_OTHERS, "KILL_OTHERS <player>");
        this.put(BaseCommandMessage.PING_MESSAGE_SELF, "PING_SELF <ping>");
        this.put(BaseCommandMessage.PING_MESSAGE_OTHERS, "PING_OTHERS <player> <ping>");
        this.put(BaseCommandMessage.RENAME_MAX_LENGTH_EXCEEDED, "RENAME_LEN <length>");
        this.put(BaseCommandMessage.RENAME_RENAMED, "RENAME_DONE <name>");
        this.put(BaseCommandMessage.REPAIR_REPAIRED_ITEM, "REPAIRED <item>");
        this.put(BaseCommandMessage.SEEN_ONLINE, "SEEN_ONLINE <player> <time>");
        this.put(BaseCommandMessage.SEEN_MESSAGE, "SEEN <player> <time>");
        this.put(BaseCommandMessage.SPAWNER_UPDATED_SPAWNER, "SPAWNER_UPDATED <type>");
        this.put(BaseCommandMessage.SPEED_SPEED_CHANGED, "SPEED <type> <value>");
        this.put(BaseCommandMessage.TELEPORT_MESSAGE, "TELEPORTED <player>");
        this.put(BaseCommandMessage.TELEPORT_HERE_MESSAGE, "TP_HERE <player>");
        this.put(BaseCommandMessage.TELEPORT_POSITION_MESSAGE, "TP_POS <x> <y> <z>");
        this.put(BaseCommandMessage.WORLD_DOESNT_EXIST, "NO_WORLD <name>");
    }

    public FakeBaseCommandsMessages put(BaseCommandMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(BaseCommandMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }

    @Override
    public List<String> experienceUsage() {
        return this.experienceUsage;
    }
}
