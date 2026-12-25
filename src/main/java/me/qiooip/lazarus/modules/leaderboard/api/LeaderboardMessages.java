package me.qiooip.lazarus.modules.leaderboard.api;

public interface LeaderboardMessages {

    String prefix();

    String message(LeaderboardMessage message);

    String playerTitle(PlayerBoardType type);

    String playerLineFormat(PlayerBoardType type);
}
