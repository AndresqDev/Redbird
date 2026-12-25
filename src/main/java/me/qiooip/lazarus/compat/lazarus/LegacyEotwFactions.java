package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.eotw.api.EotwFactions;

public final class LegacyEotwFactions implements EotwFactions {

    @Override
    public void setAllRaidable(boolean raidable) {
        FactionsManager.getInstance().setAllRaidable(raidable);
    }

    @Override
    public void setSpawnFactionState(boolean safezone, boolean deathban) {
        SystemFaction spawnFaction = (SystemFaction) FactionsManager.getInstance()
            .getFactionByName("Spawn");

        spawnFaction.setSafezone(safezone);
        spawnFaction.setDeathban(deathban);
    }

    @Override
    public void resetPlayerFactionDtr(String factionName, double dtr) {
        PlayerFaction faction = FactionsManager.getInstance()
            .getPlayerFactionByName(factionName);

        if(faction == null) return;

        faction.setDtr(dtr);
    }
}
