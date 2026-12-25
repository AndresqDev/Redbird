package me.qiooip.lazarus.modules.conquest.api;

import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface ConquestFactions {

    void setConquestDeathban(ConquestData conquest, boolean deathban);

    ConquestFactionRef searchPlayerFaction(String argument);

    void setFactionPoints(RunningConquest running, UUID factionId, int amount);

    void penalizeDeath(Player player, RunningConquest running, int penalty);

    String rewardCapper(Player capper, int points);
}
