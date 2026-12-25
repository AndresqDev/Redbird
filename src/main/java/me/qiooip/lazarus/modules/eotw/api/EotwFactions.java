package me.qiooip.lazarus.modules.eotw.api;

public interface EotwFactions {

    void setAllRaidable(boolean raidable);

    void setSpawnFactionState(boolean safezone, boolean deathban);

    void resetPlayerFactionDtr(String factionName, double dtr);
}
