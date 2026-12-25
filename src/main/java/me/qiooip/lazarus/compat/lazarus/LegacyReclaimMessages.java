package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessage;
import me.qiooip.lazarus.modules.reclaim.api.ReclaimMessages;

public final class LegacyReclaimMessages implements ReclaimMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(ReclaimMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case RECLAIM_NO_PERMISSION: return Language.RECLAIM_NO_PERMISSION;
            case RECLAIM_ALREADY_USED: return Language.RECLAIM_ALREADY_USED;
            case RECLAIM_BROADCAST_MESSAGE: return Language.RECLAIM_BROADCAST_MESSAGE;
            default: throw new IllegalArgumentException("Unknown reclaim message: " + message);
        }
    }
}
