package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessages;

public final class LegacyInventoryMessages implements InventoryMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(InventoryMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            case INVSEE_USAGE: return Language.INVSEE_USAGE;
            case FILL_BOTTLE_NO_GLASS_BOTTLE: return Language.FILL_BOTTLE_NO_GLASS_BOTTLE;
            case FILL_BOTTLE_CHEST_NOT_FOUND: return Language.FILL_BOTTLE_CHEST_NOT_FOUND;
            case FILL_BOTTLE_ALREADY_FULL: return Language.FILL_BOTTLE_ALREADY_FULL;
            case FILL_BOTTLE_FILLED: return Language.FILL_BOTTLE_FILLED;
            default: throw new IllegalArgumentException("Unknown inventory message: " + message);
        }
    }
}
