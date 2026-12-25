package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import me.qiooip.lazarus.modules.restore.api.RestoreMessages;

import java.util.EnumMap;
import java.util.Map;

public final class FakeRestoreMessages implements RestoreMessages {

    public String prefix = "P";
    public final Map<RestoreMessage, String> messages = new EnumMap<>(RestoreMessage.class);

    public FakeRestoreMessages() {
        this.put(RestoreMessage.INVENTORY_RESTORE_USAGE, "USAGE");
        this.put(RestoreMessage.INVENTORY_RESTORE_NOTHING_TO_RESTORE, "NOTHING <target>");
        this.put(RestoreMessage.INVENTORY_RESTORE_RESTORED_SENDER, "RESTORED <player> <target>");
        this.put(RestoreMessage.INVENTORY_RESTORE_RESTORED_PLAYER, "RESTORED_PLAYER <player>");
        this.put(RestoreMessage.COMMANDS_FOR_PLAYERS_ONLY, "FOR_PLAYERS_ONLY");
        this.put(RestoreMessage.COMMANDS_NO_PERMISSION, "NO_PERMISSION");
        this.put(RestoreMessage.COMMANDS_PLAYER_NOT_ONLINE, "NOT_ONLINE <player>");
    }

    public FakeRestoreMessages put(RestoreMessage message, String value) {
        this.messages.put(message, value);
        return this;
    }

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String message(RestoreMessage message) {
        String value = this.messages.get(message);
        return value != null ? value : message.name();
    }
}
