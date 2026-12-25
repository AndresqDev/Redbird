package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactions;

import java.util.ArrayList;
import java.util.List;

public final class FakeLeaderboardFactions implements LeaderboardFactions {

    public List<LeaderboardFactionSnapshot> playerFactions = new ArrayList<>();
    public int calls;

    @Override
    public List<LeaderboardFactionSnapshot> getPlayerFactions() {
        this.calls++;
        return this.playerFactions;
    }
}
