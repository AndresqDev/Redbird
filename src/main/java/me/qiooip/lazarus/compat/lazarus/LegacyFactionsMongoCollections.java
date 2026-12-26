package me.qiooip.lazarus.compat.lazarus;

import com.mongodb.client.MongoCollection;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.FactionsMongoCollections;
import org.bson.Document;

public final class LegacyFactionsMongoCollections implements FactionsMongoCollections {

    @Override
    public MongoCollection<Document> factions() {
        return Lazarus.getInstance().getMongoManager().getFactionsRepo();
    }

    @Override
    public MongoCollection<Document> players() {
        return Lazarus.getInstance().getMongoManager().getPlayersRepo();
    }
}
