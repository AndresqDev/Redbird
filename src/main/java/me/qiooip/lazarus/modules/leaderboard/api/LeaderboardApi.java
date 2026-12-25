package me.qiooip.lazarus.modules.leaderboard.api;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.type.LeaderboardType;
import org.bukkit.command.CommandSender;

import java.util.UUID;

public interface LeaderboardApi {

    PlayerCacheHolder getPlayerCacheHolder();

    FactionCacheHolder getFactionCacheHolder();

    void sendLeaderboardMessage(CommandSender sender, LeaderboardType type);

    void sendPlayerLeaderboard(CommandSender sender, PlayerBoardType type);

    void updateCacheValue(LeaderboardType type, UUID key, String name, int newValue);

    void removeFactionOnDisband(UUID factionId);

    void deleteAllLeaderboards();
}
