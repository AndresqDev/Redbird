package me.qiooip.lazarus.modules.profiles.storage;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import me.qiooip.lazarus.userdata.Userdata;
import org.bson.Document;

import java.util.Objects;
import java.util.UUID;

public final class MongoProfileStore implements ProfileStore {

    private final MongoCollection<Document> collection;
    private final MongoProfileMapper mapper;

    public MongoProfileStore(MongoCollection<Document> collection, SettingsCodec settingsCodec) {
        this.collection = Objects.requireNonNull(collection, "collection");
        this.mapper = new MongoProfileMapper(Objects.requireNonNull(settingsCodec, "settingsCodec"));
    }

    @Override
    public ProfileLookup find(UUID uuid) {
        Document document = this.collection.find(Filters.eq("_id", uuid)).first();

        if(document == null) {
            return ProfileLookup.missing();
        }

        return ProfileLookup.read(this.mapper.fromDocument(document));
    }

    @Override
    public void save(UUID uuid, Userdata userdata) {
        Document document = this.mapper.toDocument(userdata);
        this.collection.replaceOne(Filters.eq("_id", uuid), document, new ReplaceOptions().upsert(true));
    }

    @Override
    public void deleteAll() {
        this.collection.drop();
    }
}
