package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactionSnapshot;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardFactions;

import java.util.ArrayList;
import java.util.List;

public final class LegacyLeaderboardFactions implements LeaderboardFactions {

    @Override
    public List<LeaderboardFactionSnapshot> getPlayerFactions() {
        List<LeaderboardFactionSnapshot> snapshots = new ArrayList<>();

        for(Faction faction : FactionsManager.getInstance().getFactions().values()) {
            if(!(faction instanceof PlayerFaction)) continue;

            PlayerFaction playerFaction = (PlayerFaction) faction;
            snapshots.add(new LeaderboardFactionSnapshot(playerFaction.getId(), playerFaction.getName(),
                playerFaction.getKills(), playerFaction.getPoints(), playerFaction.getBalance(),
                playerFaction.getKothsCapped()));
        }

        return snapshots;
    }
}
