package me.qiooip.lazarus.modules.factions.storage;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.WriteModel;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.api.FactionsLocations;
import me.qiooip.lazarus.modules.factions.api.FactionsMongoCollections;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsStorage;
import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class MongoFactionsStorage implements FactionsStorage {

    private final FactionsMongoCollections collections;
    private final FactionsLocations locations;
    private final FactionsScheduler scheduler;

    public MongoFactionsStorage(
        FactionsMongoCollections collections,
        FactionsLocations locations,
        FactionsScheduler scheduler
    ) {
        this.collections = Objects.requireNonNull(collections, "collections");
        this.locations = Objects.requireNonNull(locations, "locations");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
    }

    @Override
    public FactionsLoadResult<Faction> loadFactions() {
        Map<UUID, Faction> factions = new HashMap<>();

        try(MongoCursor<Document> cursor = this.collections.factions().find().iterator()) {
            while(cursor.hasNext()) {
                Faction faction = MongoFactionDocuments.fromDocument(cursor.next(), this.locations);
                factions.put(faction.getId(), faction);
            }
        }

        return new FactionsLoadResult<>(factions, true, false);
    }

    @Override
    public FactionsLoadResult<FactionPlayer> loadPlayers() {
        Map<UUID, FactionPlayer> players = new HashMap<>();

        try(MongoCursor<Document> cursor = this.collections.players().find().iterator()) {
            while(cursor.hasNext()) {
                FactionPlayer factionPlayer = MongoFactionDocuments.playerFromDocument(cursor.next());
                players.put(factionPlayer.getUuid(), factionPlayer);
            }
        }

        return new FactionsLoadResult<>(players, true, false);
    }

    @Override
    public boolean writeFactions(Map<UUID, Faction> factions) {
        if(factions == null || factions.isEmpty()) return false;

        ReplaceOptions options = new ReplaceOptions().upsert(true);
        List<WriteModel<Document>> toWrite = new ArrayList<>();

        factions.values().forEach(faction -> {
            Document data = this.factionToDocument(faction);
            toWrite.add(new ReplaceOneModel<>(Filters.eq("_id", data.get("_id")), data, options));
        });

        this.collections.factions().bulkWrite(toWrite, new BulkWriteOptions().ordered(false));
        return true;
    }

    @Override
    public boolean writePlayers(Map<UUID, FactionPlayer> players) {
        if(players == null || players.isEmpty()) return false;

        ReplaceOptions options = new ReplaceOptions().upsert(true);
        List<WriteModel<Document>> toWrite = new ArrayList<>();

        players.values().forEach(factionPlayer -> {
            Document data = MongoFactionDocuments.playerToDocument(factionPlayer);
            toWrite.add(new ReplaceOneModel<>(Filters.eq("_id", data.get("_id")), data, options));
        });

        this.collections.players().bulkWrite(toWrite, new BulkWriteOptions().ordered(false));
        return true;
    }

    @Override
    public void deletePlayers() {
        this.collections.players().drop();
    }

    @Override
    public void deleteFactions() {
        this.collections.factions().drop();
    }

    @Override
    public void onFactionDisband(Faction faction) {
        this.scheduler.async(() -> {
            if(faction instanceof PlayerFaction) {
                PlayerFaction playerFaction = (PlayerFaction) faction;

                playerFaction.getMembers().keySet().forEach(uuid -> this.collections.players()
                    .deleteOne(Filters.eq("_id", uuid)));
            }

            this.collections.factions().deleteOne(Filters.eq("_id", faction.getId()));
        });
    }

    @Override
    public void onPlayerLeave(FactionPlayer factionPlayer) {
        this.scheduler.async(() -> this.collections.players()
            .deleteOne(Filters.eq("_id", factionPlayer.getUuid())));
    }

    private Document factionToDocument(Faction faction) {
        if(faction instanceof PlayerFaction) {
            return MongoFactionDocuments.playerToDocument((PlayerFaction) faction, this.locations);
        }

        return MongoFactionDocuments.systemToDocument((SystemFaction) faction);
    }
}
