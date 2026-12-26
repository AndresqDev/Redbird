package me.qiooip.lazarus.compat.lazarus;

import com.mongodb.client.MongoCollection;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.ClaimsMongoCollections;
import org.bson.Document;

public final class LegacyClaimsMongoCollections implements ClaimsMongoCollections {

    @Override
    public MongoCollection<Document> claims() {
        return Lazarus.getInstance().getMongoManager().getClaimsRepo();
    }
}
