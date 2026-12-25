package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.handlers.leaderboard.cache.FactionCacheHolder;
import me.qiooip.lazarus.handlers.leaderboard.cache.PlayerCacheHolder;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardLoadResult;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardRepository;

public final class FakeLeaderboardRepository implements LeaderboardRepository {

    public PlayerCacheHolder players = new PlayerCacheHolder();
    public FactionCacheHolder factions = new FactionCacheHolder();
    public int loadCalls;
    public int saveCalls;
    public PlayerCacheHolder savedPlayers;
    public FactionCacheHolder savedFactions;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public LeaderboardLoadResult load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return new LeaderboardLoadResult(this.players, this.factions);
    }

    @Override
    public void save(PlayerCacheHolder players, FactionCacheHolder factions) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saveCalls++;
        this.savedPlayers = players;
        this.savedFactions = factions;
    }
}
