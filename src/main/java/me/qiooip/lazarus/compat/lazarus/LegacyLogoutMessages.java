package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.api.LogoutMessages;

public final class LegacyLogoutMessages implements LogoutMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(LogoutMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case LOGOUT_TELEPORT_CANCELLED_MOVED: return Language.LOGOUT_TELEPORT_CANCELLED_MOVED;
            case LOGOUT_TELEPORT_CANCELLED_DAMAGED: return Language.LOGOUT_TELEPORT_CANCELLED_DAMAGED;
            case LOGOUT_ALREADY_RUNNING: return Language.LOGOUT_ALREADY_RUNNING;
            case LOGOUT_START_MESSAGE: return Language.LOGOUT_START_MESSAGE;
            default: throw new IllegalArgumentException("Unknown logout message: " + message);
        }
    }
}
