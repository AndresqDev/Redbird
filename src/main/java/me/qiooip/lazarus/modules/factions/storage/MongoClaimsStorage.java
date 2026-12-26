package me.qiooip.lazarus.modules.factions.storage;

import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.WriteModel;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.api.ClaimsMongoCollections;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class MongoClaimsStorage implements ClaimsStorage {

    private final ClaimsMongoCollections collections;
    private final ClaimsScheduler scheduler;
    private final File claimsFile;

    public MongoClaimsStorage(ClaimsMongoCollections collections, ClaimsScheduler scheduler) {
        this(collections, scheduler, null);
    }

    public MongoClaimsStorage(ClaimsMongoCollections collections, ClaimsScheduler scheduler, File claimsFile) {
        this.collections = Objects.requireNonNull(collections, "collections");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.claimsFile = claimsFile;
    }

    @Override
    public File claimsFile() {
        return this.claimsFile;
    }

    @Override
    public ClaimsLoadResult load() {
        List<Claim> claims = new ArrayList<>();

        try(MongoCursor<Document> cursor = this.collections.claims().find().iterator()) {
            while(cursor.hasNext()) {
                claims.add(this.claimFromDocument(cursor.next()));
            }
        }

        return new ClaimsLoadResult(claims, true, false);
    }

    @Override
    public boolean write(List<Claim> claims) {
        if(claims == null || claims.isEmpty()) return false;

        ReplaceOptions options = new ReplaceOptions().upsert(true);
        List<WriteModel<Document>> toWrite = new ArrayList<>();

        claims.forEach(claim -> {
            Document data = this.claimToDocument(claim);
            toWrite.add(new ReplaceOneModel<>(Filters.eq("_id", data.get("_id")), data, options));
        });

        this.collections.claims().bulkWrite(toWrite, new BulkWriteOptions().ordered(false));
        return true;
    }

    @Override
    public void deleteAll() {
        this.collections.claims().drop();
    }

    @Override
    public void onClaimRemove(FactionClaimChangeEvent event) {
        this.scheduler.async(() -> event.getClaims().forEach(claim -> this
            .collections.claims().deleteOne(Filters.eq("_id", claim.getId()))));
    }

    private Document claimToDocument(Claim claim) {
        ObjectId claimId = claim.getId() == null ? new ObjectId() : claim.getId();

        return new Document("_id", claimId)
            .append("ownerId", claim.getOwnerId())
            .append("worldName", claim.getWorldName())
            .append("minX", claim.getMinX())
            .append("maxX", claim.getMaxX())
            .append("minZ", claim.getMinZ())
            .append("maxZ", claim.getMaxZ());
    }

    private Claim claimFromDocument(Document document) {
        Claim claim = new Claim();

        claim.setId(document.getObjectId("_id"));
        claim.setOwnerId((UUID) document.get("ownerId"));
        claim.setWorldName(document.getString("worldName"));
        claim.setMinX(document.getInteger("minX"));
        claim.setMaxX(document.getInteger("maxX"));
        claim.setMinZ(document.getInteger("minZ"));
        claim.setMaxZ(document.getInteger("maxZ"));

        return claim;
    }
}
