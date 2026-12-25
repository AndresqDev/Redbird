package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import me.qiooip.lazarus.modules.restore.api.RestoreMessages;

public final class LegacyRestoreMessages implements RestoreMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(RestoreMessage message) {
        switch(message) {
            case INVENTORY_RESTORE_USAGE: return Language.INVENTORY_RESTORE_USAGE;
            case INVENTORY_RESTORE_NOTHING_TO_RESTORE: return Language.INVENTORY_RESTORE_NOTHING_TO_RESTORE;
            case INVENTORY_RESTORE_RESTORED_SENDER: return Language.INVENTORY_RESTORE_RESTORED_SENDER;
            case INVENTORY_RESTORE_RESTORED_PLAYER: return Language.INVENTORY_RESTORE_RESTORED_PLAYER;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            default: throw new IllegalArgumentException("Unknown restore message: " + message);
        }
    }
}
