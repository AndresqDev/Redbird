package me.qiooip.lazarus.modules.factions.storage;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonCodec;
import me.qiooip.lazarus.modules.factions.api.FactionsJsonFiles;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class JsonFactionsStorage implements FactionsStorage {

    private final FactionsJsonFiles files;
    private final FactionsJsonCodec codec;

    public JsonFactionsStorage(FactionsJsonFiles files, FactionsJsonCodec codec) {
        this.files = Objects.requireNonNull(files, "files");
        this.codec = Objects.requireNonNull(codec, "codec");
    }

    @Override
    public FactionsLoadResult<Faction> loadFactions() {
        String content = this.files.readFactions();
        if(content == null) {
            return new FactionsLoadResult<>(new HashMap<>(), false, false);
        }
        return new FactionsLoadResult<>(this.codec.decodeFactions(content), true, false);
    }

    @Override
    public FactionsLoadResult<FactionPlayer> loadPlayers() {
        String content = this.files.readPlayers();
        if(content == null) {
            return new FactionsLoadResult<>(new HashMap<>(), false, true);
        }
        return new FactionsLoadResult<>(this.codec.decodePlayers(content), true, true);
    }

    @Override
    public boolean writeFactions(Map<UUID, Faction> factions) {
        this.files.writeFactions(this.codec.encodeFactions(factions));
        return true;
    }

    @Override
    public boolean writePlayers(Map<UUID, FactionPlayer> players) {
        this.files.writePlayers(this.codec.encodePlayers(players));
        return true;
    }

    @Override
    public void deletePlayers() {
        this.files.deletePlayers();
    }

    @Override
    public void deleteFactions() {
    }

    @Override
    public void onFactionDisband(Faction faction) {
    }

    @Override
    public void onPlayerLeave(FactionPlayer factionPlayer) {
    }
}
