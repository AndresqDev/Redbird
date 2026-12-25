package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessage;
import me.qiooip.lazarus.modules.rankrevive.api.RankReviveMessages;

public final class LegacyRankReviveMessages implements RankReviveMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(RankReviveMessage message) {
        switch(message) {
            case COMMANDS_FOR_PLAYERS_ONLY: return Language.COMMANDS_FOR_PLAYERS_ONLY;
            case COMMANDS_PLAYER_NOT_FOUND: return Language.COMMANDS_PLAYER_NOT_FOUND;
            case RANK_REVIVE_USAGE: return Language.RANK_REVIVE_USAGE;
            case RANK_REVIVE_NO_PERMISSION: return Language.RANK_REVIVE_NO_PERMISSION;
            case RANK_REVIVE_NOT_DEATHBANNED: return Language.RANK_REVIVE_NOT_DEATHBANNED;
            case RANK_REVIVE_COOLDOWN_ACTIVE: return Language.RANK_REVIVE_COOLDOWN_ACTIVE;
            case RANK_REVIVE_BROADCAST_MESSAGE: return Language.RANK_REVIVE_BROADCAST_MESSAGE;
            default: throw new IllegalArgumentException("Unknown rank revive message: " + message);
        }
    }
}
