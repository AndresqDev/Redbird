package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactionRef;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class FakeConquestFactions implements ConquestFactions {

    public final List<Boolean> deathbanValues = new ArrayList<>();
    public final List<ConquestData> deathbanConquests = new ArrayList<>();
    public final List<String> searchArguments = new ArrayList<>();
    public final List<UUID> pointFactions = new ArrayList<>();
    public final List<Integer> pointAmounts = new ArrayList<>();
    public final List<RunningConquest> pointRunnings = new ArrayList<>();
    public final List<Player> penaltyPlayers = new ArrayList<>();
    public final List<RunningConquest> penaltyRunnings = new ArrayList<>();
    public final List<Integer> penalties = new ArrayList<>();
    public final List<Player> rewardPlayers = new ArrayList<>();
    public final List<Integer> rewardPoints = new ArrayList<>();
    public ConquestFactionRef searchResult = new ConquestFactionRef(
        UUID.fromString("00000000-0000-0000-0000-000000000031"), "Faction");
    public String rewardName = "Faction";
    public RuntimeException rewardFailure;

    @Override
    public void setConquestDeathban(ConquestData conquest, boolean deathban) {
        this.deathbanValues.add(deathban);
        this.deathbanConquests.add(conquest);
    }

    @Override
    public ConquestFactionRef searchPlayerFaction(String argument) {
        this.searchArguments.add(argument);
        return this.searchResult;
    }

    @Override
    public void setFactionPoints(RunningConquest running, UUID factionId, int amount) {
        this.pointRunnings.add(running);
        this.pointFactions.add(factionId);
        this.pointAmounts.add(amount);
    }

    @Override
    public void penalizeDeath(Player player, RunningConquest running, int penalty) {
        this.penaltyPlayers.add(player);
        this.penaltyRunnings.add(running);
        this.penalties.add(penalty);
    }

    @Override
    public String rewardCapper(Player capper, int points) {
        this.rewardPlayers.add(capper);
        this.rewardPoints.add(points);
        if(this.rewardFailure != null) {
            throw this.rewardFailure;
        }
        return this.rewardName;
    }
}
