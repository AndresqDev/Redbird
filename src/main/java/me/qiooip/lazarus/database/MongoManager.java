package me.qiooip.lazarus.database;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.config.ConfigFile;
import org.bson.Document;

import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

@Getter
public class MongoManager {

    private final MongoClient mongo;
    private MongoDatabase database;

    private final MongoCollection<Document> claimsRepo;
    private final MongoCollection<Document> factionsRepo;
    private final MongoCollection<Document> playersRepo;
    private final MongoCollection<Document> userdataRepo;

    public MongoManager() {
        ConfigFile config = Lazarus.getInstance().getConfig();
        String databaseName = config.getString("MONGO.DATABASE_NAME");
        boolean authEnabled = config.getBoolean("MONGO.AUTH.ENABLED");
        boolean useConnectionString = config.getBoolean("MONGO.USE_CONNECTION_STRING");
        String connectionString = config.getString("MONGO.CONNECTION_STRING");
        String serverIp = config.getString("MONGO.SERVER_IP");
        int serverPort = config.getInt("MONGO.SERVER_PORT");
        String user = config.getString("MONGO.AUTH.USER");
        String password = config.getString("MONGO.AUTH.PASSWORD");

        Logger.getLogger("org.mongodb.driver").setLevel(Level.WARNING);

        MongoClientSettings.Builder settings = MongoClientSettings.builder();
        settings.applyConnectionString(useConnectionString
            ? new ConnectionString(connectionString)
            : new ConnectionString("mongodb://" + serverIp + ":" + serverPort));
        settings.applyToConnectionPoolSettings(builder -> builder.maxConnectionIdleTime(60, TimeUnit.SECONDS));
        settings.retryWrites(true);

        if(authEnabled && !useConnectionString) {
            settings.credential(MongoCredential.createCredential(user, databaseName, password.toCharArray()));
        }

        this.mongo = MongoClients.create(settings.build());
        MongoDatabase database = this.mongo.getDatabase(databaseName);

        this.claimsRepo = database.getCollection("claims");
        this.factionsRepo = database.getCollection("factions");
        this.playersRepo = database.getCollection("players");
        this.userdataRepo = database.getCollection("userdata");
    }

    public void disable() {
        this.mongo.close();
    }
}
