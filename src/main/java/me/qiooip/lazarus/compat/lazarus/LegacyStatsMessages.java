package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.stats.api.StatsMessage;
import me.qiooip.lazarus.modules.stats.api.StatsMessages;

public final class LegacyStatsMessages implements StatsMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(StatsMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_PLAYER_NOT_ONLINE: return Language.COMMANDS_PLAYER_NOT_ONLINE;
            default: throw new IllegalArgumentException("Unknown stats message: " + message);
        }
    }
}
