package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLog;

public final class LegacyLeaderboardLog implements LeaderboardLog {

    @Override
    public void log(String message) {
        Lazarus.getInstance().log(message);
    }
}
