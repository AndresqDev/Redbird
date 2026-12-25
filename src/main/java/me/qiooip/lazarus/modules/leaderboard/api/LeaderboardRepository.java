package me.qiooip.lazarus.modules.leaderboard.api;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;

public interface LeaderboardRepository {

    LeaderboardLoadResult load();

    void save(PlayerCacheHolder players, FactionCacheHolder factions);
}
