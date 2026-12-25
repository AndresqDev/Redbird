package me.qiooip.lazarus.modules.leaderboard.api;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;

public final class LeaderboardLoadResult {

    private final PlayerCacheHolder players;
    private final FactionCacheHolder factions;

    public LeaderboardLoadResult(PlayerCacheHolder players, FactionCacheHolder factions) {
        this.players = players;
        this.factions = factions;
    }

    public PlayerCacheHolder getPlayers() {
        return this.players;
    }

    public FactionCacheHolder getFactions() {
        return this.factions;
    }
}
