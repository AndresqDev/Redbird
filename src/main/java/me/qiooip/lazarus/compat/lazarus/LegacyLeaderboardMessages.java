package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessage;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardMessages;
import me.qiooip.lazarus.modules.leaderboard.api.PlayerBoardType;

public final class LegacyLeaderboardMessages implements LeaderboardMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(LeaderboardMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case LEADERBOARDS_COMMAND_USAGE: return Language.LEADERBOARDS_COMMAND_USAGE;
            case LEADERBOARDS_TYPE_DOESNT_EXIST: return Language.LEADERBOARDS_TYPE_DOESNT_EXIST;
            case LEADERBOARDS_KITMAP_MODE_ONLY: return Language.LEADERBOARDS_KITMAP_MODE_ONLY;
            case LEADERBOARDS_NO_LEADERBOARDS: return Language.LEADERBOARDS_NO_LEADERBOARDS;
            case LEADERBOARDS_COMMAND_HEADER: return Language.LEADERBOARDS_COMMAND_HEADER;
            case LEADERBOARDS_COMMAND_FOOTER: return Language.LEADERBOARDS_COMMAND_FOOTER;
            default: throw new IllegalArgumentException("Unknown leaderboard message: " + message);
        }
    }

    @Override
    public String playerTitle(PlayerBoardType type) {
        switch(type) {
            case KILLS: return Language.LEADERBOARDS_KILLS_TITLE;
            case DEATHS: return Language.LEADERBOARDS_DEATHS_TITLE;
            case BALANCE: return Language.LEADERBOARDS_BALANCE_TITLE;
            case KILLSTREAK: return Language.LEADERBOARDS_KILLSTREAK_TITLE;
            default: throw new IllegalArgumentException("Unknown player leaderboard: " + type);
        }
    }

    @Override
    public String playerLineFormat(PlayerBoardType type) {
        switch(type) {
            case KILLS: return Language.LEADERBOARDS_KILLS_LINE_FORMAT;
            case DEATHS: return Language.LEADERBOARDS_DEATHS_LINE_FORMAT;
            case BALANCE: return Language.LEADERBOARDS_BALANCE_LINE_FORMAT;
            case KILLSTREAK: return Language.LEADERBOARDS_KILLSTREAK_LINE_FORMAT;
            default: throw new IllegalArgumentException("Unknown player leaderboard: " + type);
        }
    }
}
