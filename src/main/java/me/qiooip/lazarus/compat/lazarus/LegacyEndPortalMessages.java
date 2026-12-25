package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessage;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessages;

public final class LegacyEndPortalMessages implements EndPortalMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(EndPortalMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case SELECTOR_ADDED_TO_INVENTORY: return Language.ENDPORTAL_SELECTOR_ADDED_TO_INVENTORY;
            case NOT_END_PORTAL_FRAME: return Language.ENDPORTAL_NOT_END_PORTAL_FRAME;
            case SELECTION_TOO_BIG_OR_SMALL: return Language.ENDPORTAL_SELECTION_TOO_BIG_OR_SMALL;
            case WRONG_ELEVATION: return Language.ENDPORTAL_WRONG_ELEVATION;
            default: throw new IllegalArgumentException("Unknown end portal message: " + message);
        }
    }
}
