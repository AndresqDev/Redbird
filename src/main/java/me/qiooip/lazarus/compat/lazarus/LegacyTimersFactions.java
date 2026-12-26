package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFaction;
import me.qiooip.lazarus.modules.timers.api.TimersFactions;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LegacyTimersFactions implements TimersFactions {

    @Override
    public List<TimersFaction> playerFactions() {
        List<TimersFaction> factions = new ArrayList<>();

        for(Faction faction : FactionsManager.getInstance().getFactions().values()) {
            if(!(faction instanceof PlayerFaction)) continue;
            factions.add(new LegacyTimersFaction((PlayerFaction) faction));
        }

        return factions;
    }

    @Override
    public TimersFaction playerFaction(UUID uuid) {
        PlayerFaction faction = FactionsManager.getInstance().getPlayerFactionByUuid(uuid);
        return faction == null ? null : new LegacyTimersFaction(faction);
    }

    @Override
    public void removeStuckInitialLocation(Player player) {
        FactionsManager.getInstance().removeStuckInitialLocation(player);
    }
}
