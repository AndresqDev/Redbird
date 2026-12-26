package me.qiooip.lazarus.modules.factions.storage;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.ConquestFaction;
import me.qiooip.lazarus.factions.type.DtcFaction;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.MountainFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.factions.type.SystemFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsLocations;
import org.bson.Document;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class MongoFactionDocuments {

    private MongoFactionDocuments() {
    }

    public static Document playerToDocument(PlayerFaction faction, FactionsLocations locations) {
        return new Document("_id", faction.getId())
            .append("name", faction.getName())
            .append("deathban", faction.isDeathban())
            .append("dtr", faction.getDtr())
            .append("announcement", faction.getAnnouncement())
            .append("balance", faction.getBalance())
            .append("lives", faction.getLives())
            .append("points", faction.getPoints())
            .append("kills", faction.getKills())
            .append("kothsCapped", faction.getKothsCapped())
            .append("home", locations.locationToString(faction.getHome()))
            .append("open", faction.isOpen())
            .append("autoRevive", faction.isAutoRevive())
            .append("friendlyFire", faction.isFriendlyFire())
            .append("allies", faction.getAllies());
    }

    public static Document systemToDocument(SystemFaction faction) {
        return new Document("_id", faction.getId())
            .append("type", typeName(faction.getClass()))
            .append("name", faction.getName())
            .append("deathban", faction.isDeathban())
            .append("safezone", faction.isSafezone())
            .append("enderpearls", faction.isEnderpearls())
            .append("abilities", faction.isAbilities())
            .append("color", faction.getColor().replace('§', '&'));
    }

    public static Faction fromDocument(Document document, FactionsLocations locations) {
        if(document.getString("type") == null) {
            PlayerFaction faction = new PlayerFaction();

            faction.setId((UUID) document.get("_id"));
            faction.setName(document.getString("name"));
            faction.setDeathban(document.getBoolean("deathban"));
            faction.setDtrOnLoad(document.getDouble("dtr"));
            faction.setAnnouncement(document.getString("announcement"));
            faction.setBalance(document.getInteger("balance"));
            faction.setLives(document.getInteger("lives"));
            faction.setPoints(document.getInteger("points"));
            faction.setKills(document.getInteger("kills"));
            faction.setKothsCapped(document.getInteger("kothsCapped"));
            faction.setHome(locations.stringToLocation(document.getString("home")));
            faction.setOpen(document.getBoolean("open"));
            faction.setAutoRevive(document.getBoolean("autoRevive"));
            faction.setFriendlyFire(document.getBoolean("friendlyFire"));
            faction.setAllies(document.get("allies", new ArrayList<>()));

            return faction;
        }

        SystemFaction faction = null;

        try {
            faction = (SystemFaction) factionClass(document.getString("type")).newInstance();

            faction.setId((UUID) document.get("_id"));
            faction.setName(document.getString("name"));
            faction.setDeathban(document.getBoolean("deathban"));
            faction.setSafezone(document.getBoolean("safezone"));
            faction.setEnderpearls(document.getBoolean("enderpearls"));
            faction.setAbilities(document.getBoolean("abilities"));
            faction.setColor(ChatColor.translateAlternateColorCodes('&', document.getString("color")));
        } catch(InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }

        return faction;
    }

    public static Document playerToDocument(FactionPlayer factionPlayer) {
        return new Document("_id", factionPlayer.getUuid())
            .append("factionId", factionPlayer.getFactionId())
            .append("role", factionPlayer.getRole().name())
            .append("chatType", factionPlayer.getChatType().name());
    }

    public static FactionPlayer playerFromDocument(Document document) {
        FactionPlayer factionPlayer = new FactionPlayer();

        factionPlayer.setUuid((UUID) document.get("_id"));
        factionPlayer.setFactionId((UUID) document.get("factionId"));
        factionPlayer.setRole(Role.valueOf(document.getString("role")));
        factionPlayer.setChatType(ChatType.valueOf(document.getString("chatType")));

        return factionPlayer;
    }

    private static String typeName(Class<?> clazz) {
        if(clazz == ConquestFaction.class) {
            return "ConquestFaction";
        }
        if(clazz == DtcFaction.class) {
            return "DtcFaction";
        }
        if(clazz == KothFaction.class) {
            return "KothFaction";
        }
        if(clazz == MountainFaction.class) {
            return "MountainFaction";
        }
        if(clazz == PlayerFaction.class) {
            return "PlayerFaction";
        }
        if(clazz == RoadFaction.class) {
            return "RoadFaction";
        }
        if(clazz == SpawnFaction.class) {
            return "SpawnFaction";
        }
        if(clazz == SystemFaction.class) {
            return "SystemFaction";
        }

        throw new RuntimeException("Invalid faction class type");
    }

    private static Class<?> factionClass(String name) {
        switch(name) {
            case "ConquestFaction":
                return ConquestFaction.class;
            case "DtcFaction":
                return DtcFaction.class;
            case "KothFaction":
                return KothFaction.class;
            case "MountainFaction":
                return MountainFaction.class;
            case "PlayerFaction":
                return PlayerFaction.class;
            case "RoadFaction":
                return RoadFaction.class;
            case "SpawnFaction":
                return SpawnFaction.class;
            case "SystemFaction":
                return SystemFaction.class;
            default:
                throw new RuntimeException("Invalid faction type");
        }
    }
}
