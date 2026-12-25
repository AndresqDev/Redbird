package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactionRef;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactions;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyConquestFactions implements ConquestFactions {

    @Override
    public void setConquestDeathban(ConquestData conquest, boolean deathban) {
        conquest.getFaction().setDeathban(deathban);
    }

    @Override
    public ConquestFactionRef searchPlayerFaction(String argument) {
        PlayerFaction faction = FactionsManager.getInstance().searchForFaction(argument);
        return faction == null ? null : new ConquestFactionRef(faction.getId(), faction.getName());
    }

    @Override
    public void setFactionPoints(RunningConquest running, UUID factionId, int amount) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFactionByUuid(factionId);
        running.setPoints(faction, amount);
    }

    @Override
    public void penalizeDeath(Player player, RunningConquest running, int penalty) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(player);
        if(faction == null) return;
        if(!running.getFactionPoints().containsKey(faction)) return;

        running.removePoints(faction, penalty);
    }

    @Override
    public String rewardCapper(Player capper, int points) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFaction(capper);
        faction.incrementPoints(points);
        return faction.getName();
    }
}
