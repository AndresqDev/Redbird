package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;

import java.util.Map;
import java.util.UUID;

public interface FactionsStorage {

    FactionsLoadResult<Faction> loadFactions();

    FactionsLoadResult<FactionPlayer> loadPlayers();

    boolean writeFactions(Map<UUID, Faction> factions);

    boolean writePlayers(Map<UUID, FactionPlayer> players);

    void deletePlayers();

    void deleteFactions();

    void onFactionDisband(Faction faction);

    void onPlayerLeave(FactionPlayer factionPlayer);
}
