package me.qiooip.lazarus.modules.leaderboard.api;

import java.util.UUID;

public interface LeaderboardEventListener {

    void onPlayerUsernameChange(LeaderboardPlayerSnapshot snapshot, String newName);

    void onPlayerValueChange(UUID playerId, String playerName, PlayerBoardType type, int newValue);

    void onFactionRename(LeaderboardFactionSnapshot snapshot, String newName);

    void onFactionValueChange(UUID factionId, String factionName, FactionBoardType type, int newValue);

    void onFactionDisband(UUID factionId);
}
