package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeFactionsStorage implements FactionsStorage {

    public final Map<UUID, Faction> loadedFactions = new LinkedHashMap<>();
    public final Map<UUID, FactionPlayer> loadedPlayers = new LinkedHashMap<>();
    public final List<Map<UUID, Faction>> savedFactions = new ArrayList<>();
    public final List<Map<UUID, FactionPlayer>> savedPlayers = new ArrayList<>();
    public final List<Faction> disbandHooks = new ArrayList<>();
    public final List<FactionPlayer> leaveHooks = new ArrayList<>();
    public boolean announceFactionsLoaded = true;
    public boolean announcePlayersLoaded = true;
    public boolean retainsOrphanPlayers;
    public boolean writeFactionsResult = true;
    public boolean writePlayersResult = true;
    public RuntimeException loadFactionsFailure;
    public RuntimeException loadPlayersFailure;
    public RuntimeException writeFactionsFailure;
    public RuntimeException writePlayersFailure;
    public int loadFactionsCalls;
    public int loadPlayersCalls;
    public int deletePlayersCalls;
    public int deleteFactionsCalls;

    @Override
    public FactionsLoadResult<Faction> loadFactions() {
        this.loadFactionsCalls++;
        if(this.loadFactionsFailure != null) {
            throw this.loadFactionsFailure;
        }
        return new FactionsLoadResult<>(new HashMap<>(this.loadedFactions), this.announceFactionsLoaded, false);
    }

    @Override
    public FactionsLoadResult<FactionPlayer> loadPlayers() {
        this.loadPlayersCalls++;
        if(this.loadPlayersFailure != null) {
            throw this.loadPlayersFailure;
        }
        return new FactionsLoadResult<>(new HashMap<>(this.loadedPlayers), this.announcePlayersLoaded,
            this.retainsOrphanPlayers);
    }

    @Override
    public boolean writeFactions(Map<UUID, Faction> factions) {
        if(this.writeFactionsFailure != null) {
            throw this.writeFactionsFailure;
        }
        this.savedFactions.add(new HashMap<>(factions));
        return this.writeFactionsResult;
    }

    @Override
    public boolean writePlayers(Map<UUID, FactionPlayer> players) {
        if(this.writePlayersFailure != null) {
            throw this.writePlayersFailure;
        }
        this.savedPlayers.add(new HashMap<>(players));
        return this.writePlayersResult;
    }

    @Override
    public void deletePlayers() {
        this.deletePlayersCalls++;
    }

    @Override
    public void deleteFactions() {
        this.deleteFactionsCalls++;
    }

    @Override
    public void onFactionDisband(Faction faction) {
        this.disbandHooks.add(faction);
    }

    @Override
    public void onPlayerLeave(FactionPlayer factionPlayer) {
        this.leaveHooks.add(factionPlayer);
    }
}
