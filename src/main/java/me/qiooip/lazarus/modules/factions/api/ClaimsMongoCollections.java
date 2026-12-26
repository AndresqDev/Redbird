package me.qiooip.lazarus.modules.factions.api;

import com.mongodb.client.MongoCollection;
import org.bson.Document;

public interface ClaimsMongoCollections {

    MongoCollection<Document> claims();
}
