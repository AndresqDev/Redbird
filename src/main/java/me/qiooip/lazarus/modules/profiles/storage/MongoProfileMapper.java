package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.userdata.Userdata;
import org.bson.Document;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public final class MongoProfileMapper {

    private final SettingsCodec settingsCodec;

    public MongoProfileMapper(SettingsCodec settingsCodec) {
        this.settingsCodec = settingsCodec;
    }

    public Document toDocument(Userdata data) {
        return new Document("_id", data.getUuid())
            .append("name", data.getName())
            .append("kills", data.getKills())
            .append("deaths", data.getDeaths())
            .append("killstreak", data.getKillstreak())
            .append("highestKillstreak", data.getHighestKillstreak())
            .append("balance", data.getBalance())
            .append("lives", data.getLives())
            .append("spawnCredits", data.getSpawnCredits())
            .append("reclaimUsed", data.isReclaimUsed())
            .append("settings", this.settingsCodec.encode(data.getSettings()))
            .append("ignoring", data.getIgnoring())
            .append("notes", data.getNotes())
            .append("lastKills", data.getLastKills())
            .append("lastDeaths", data.getLastDeaths())
            .append("kitDelays", data.getKitDelays());
    }

    public Userdata fromDocument(Document document) {
        Userdata data = new Userdata();

        data.setUuid((UUID) document.get("_id"));
        data.setName(document.getString("name"));
        data.setKills(document.getInteger("kills"));
        data.setDeaths(document.getInteger("deaths"));
        data.setKillstreak(document.getInteger("killstreak"));
        data.setHighestKillstreak(document.getInteger("highestKillstreak"));
        data.setBalance(document.getInteger("balance"));
        data.setLives(document.getInteger("lives"));
        data.setSpawnCredits(document.getInteger("spawnCredits"));
        data.setReclaimUsed(document.getBoolean("reclaimUsed"));
        data.setSettings(this.settingsCodec.decode(document.getString("settings")));
        data.setIgnoring(document.get("ignoring", new ArrayList<>()));
        data.setNotes(document.get("notes", new ArrayList<>()));
        data.setLastKills(document.get("lastKills", new ArrayList<>()));
        data.setLastDeaths(document.get("lastDeaths", new ArrayList<>()));
        data.setKitDelays(document.get("kitDelays", new HashMap<>()));

        return data;
    }
}
