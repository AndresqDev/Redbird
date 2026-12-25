package me.qiooip.lazarus.modules.leaderboard.api;

import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;

public interface LeaderboardEvents {

    void bind(LeaderboardEventListener listener);

    void unbind();

    void fireUpdate(PlayerBoardType type);

    void fireUpdate(FactionBoardType type);

    void fireUpdate(LeaderboardType type);
}
