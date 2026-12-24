package me.qiooip.lazarus.modules.profiles.storage;

import me.qiooip.lazarus.modules.profiles.support.ProfileTestSupport;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bson.Document;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MongoProfileMapperTest {

    private final MongoProfileMapper mapper = new MongoProfileMapper(new SettingsCodec());

    @Test
    void toDocumentWritesExactFieldsInLegacyOrder() {
        UUID uuid = UUID.randomUUID();
        UUID ignored = UUID.randomUUID();
        Userdata data = ProfileTestSupport.newUserdata(uuid, "Alice");
        data.setKills(7);
        data.setDeaths(3);
        data.setKillstreak(2);
        data.setHighestKillstreak(9);
        data.setBalance(1234);
        data.setLives(4);
        data.setSpawnCredits(5);
        data.setReclaimUsed(true);
        Settings settings = new Settings();
        settings.setFoundOre(true);
        settings.setSounds(false);
        settings.setMessages(true);
        settings.setScoreboard(false);
        settings.setDeathMessages(true);
        settings.setPublicChat(false);
        settings.setCobble(true);
        settings.setLightning(false);
        data.setSettings(settings);
        List<UUID> ignoring = new ArrayList<>();
        ignoring.add(ignored);
        data.setIgnoring(ignoring);
        data.setNotes(new ArrayList<>(Arrays.asList("note-1", "note-2")));
        data.setLastKills(new ArrayList<>(Arrays.asList("kill-1")));
        data.setLastDeaths(new ArrayList<>(Arrays.asList("death-1")));
        Map<String, Long> delays = new HashMap<>();
        delays.put("Archer", 5000L);
        data.setKitDelays(delays);

        Document document = this.mapper.toDocument(data);

        assertEquals(Arrays.asList(
            "_id", "name", "kills", "deaths", "killstreak", "highestKillstreak",
            "balance", "lives", "spawnCredits", "reclaimUsed", "settings",
            "ignoring", "notes", "lastKills", "lastDeaths", "kitDelays"
        ), new ArrayList<>(document.keySet()));
        assertEquals(uuid, document.get("_id"));
        assertEquals("Alice", document.getString("name"));
        assertEquals(7, document.getInteger("kills"));
        assertEquals(3, document.getInteger("deaths"));
        assertEquals(2, document.getInteger("killstreak"));
        assertEquals(9, document.getInteger("highestKillstreak"));
        assertEquals(1234, document.getInteger("balance"));
        assertEquals(4, document.getInteger("lives"));
        assertEquals(5, document.getInteger("spawnCredits"));
        assertTrue(document.getBoolean("reclaimUsed"));
        assertEquals("10101010", document.getString("settings"));
        assertEquals(ignoring, document.get("ignoring"));
        assertEquals(Arrays.asList("note-1", "note-2"), document.get("notes"));
        assertEquals(Arrays.asList("kill-1"), document.get("lastKills"));
        assertEquals(Arrays.asList("death-1"), document.get("lastDeaths"));
        assertEquals(delays, document.get("kitDelays"));
        assertFalse(document.containsKey("lastLocation"));
    }

    @Test
    void fromDocumentReadsAllFieldsAndSettings() {
        UUID uuid = UUID.randomUUID();
        UUID ignored = UUID.randomUUID();
        List<UUID> ignoring = new ArrayList<>();
        ignoring.add(ignored);
        List<String> notes = new ArrayList<>(Arrays.asList("note-1", "note-2"));
        List<String> lastKills = new ArrayList<>(Arrays.asList("kill-1"));
        List<String> lastDeaths = new ArrayList<>(Arrays.asList("death-1"));
        Map<String, Long> delays = new HashMap<>();
        delays.put("Archer", 5000L);
        Document document = new Document("_id", uuid)
            .append("name", "Alice")
            .append("kills", 7)
            .append("deaths", 3)
            .append("killstreak", 2)
            .append("highestKillstreak", 9)
            .append("balance", 1234)
            .append("lives", 4)
            .append("spawnCredits", 5)
            .append("reclaimUsed", true)
            .append("settings", "10101010")
            .append("ignoring", ignoring)
            .append("notes", notes)
            .append("lastKills", lastKills)
            .append("lastDeaths", lastDeaths)
            .append("kitDelays", delays);

        Userdata data = this.mapper.fromDocument(document);

        assertEquals(uuid, data.getUuid());
        assertEquals("Alice", data.getName());
        assertEquals(7, data.getKills());
        assertEquals(3, data.getDeaths());
        assertEquals(2, data.getKillstreak());
        assertEquals(9, data.getHighestKillstreak());
        assertEquals(1234, data.getBalance());
        assertEquals(4, data.getLives());
        assertEquals(5, data.getSpawnCredits());
        assertTrue(data.isReclaimUsed());
        assertTrue(data.getSettings().isFoundOre());
        assertFalse(data.getSettings().isSounds());
        assertTrue(data.getSettings().isMessages());
        assertFalse(data.getSettings().isScoreboard());
        assertTrue(data.getSettings().isDeathMessages());
        assertFalse(data.getSettings().isPublicChat());
        assertTrue(data.getSettings().isCobble());
        assertFalse(data.getSettings().isLightning());
        assertEquals(ignoring, data.getIgnoring());
        assertEquals(notes, data.getNotes());
        assertEquals(lastKills, data.getLastKills());
        assertEquals(lastDeaths, data.getLastDeaths());
        assertEquals(delays, data.getKitDelays());
        assertNull(data.getLastLocation());
    }

    @Test
    void fromPartialDocumentDefaultsSettingsListsAndMapOnly() {
        UUID uuid = UUID.randomUUID();
        Document document = primitiveDocument(uuid, "Bob");

        Userdata data = this.mapper.fromDocument(document);

        assertEquals(uuid, data.getUuid());
        assertEquals("Bob", data.getName());
        assertTrue(data.getSettings().isFoundOre());
        assertTrue(data.getSettings().isSounds());
        assertTrue(data.getSettings().isMessages());
        assertTrue(data.getSettings().isScoreboard());
        assertTrue(data.getSettings().isDeathMessages());
        assertTrue(data.getSettings().isPublicChat());
        assertTrue(data.getSettings().isCobble());
        assertTrue(data.getSettings().isLightning());
        assertInstanceOf(ArrayList.class, data.getIgnoring());
        assertTrue(data.getIgnoring().isEmpty());
        assertInstanceOf(ArrayList.class, data.getNotes());
        assertTrue(data.getNotes().isEmpty());
        assertInstanceOf(ArrayList.class, data.getLastKills());
        assertTrue(data.getLastKills().isEmpty());
        assertInstanceOf(ArrayList.class, data.getLastDeaths());
        assertTrue(data.getLastDeaths().isEmpty());
        assertInstanceOf(HashMap.class, data.getKitDelays());
        assertTrue(data.getKitDelays().isEmpty());
    }

    @Test
    void fromDocumentAllowsMissingNameAsNull() {
        UUID uuid = UUID.randomUUID();
        Document document = primitiveDocument(uuid, "ignored");
        document.remove("name");

        Userdata data = this.mapper.fromDocument(document);

        assertNull(data.getName());
    }

    @Test
    void fromDocumentThrowsNullPointerExceptionForMissingNumericPrimitives() {
        UUID uuid = UUID.randomUUID();
        List<String> keys = Arrays.asList(
            "kills", "deaths", "killstreak", "highestKillstreak", "balance", "lives", "spawnCredits");

        for(String key : keys) {
            Document document = primitiveDocument(uuid, "Bob");
            document.remove(key);

            assertThrows(NullPointerException.class, () -> this.mapper.fromDocument(document), key);
        }
    }

    @Test
    void fromDocumentThrowsNullPointerExceptionForMissingReclaimUsed() {
        UUID uuid = UUID.randomUUID();
        Document document = primitiveDocument(uuid, "Bob");
        document.remove("reclaimUsed");

        assertThrows(NullPointerException.class, () -> this.mapper.fromDocument(document));
    }

    private static Document primitiveDocument(UUID uuid, String name) {
        return new Document("_id", uuid)
            .append("name", name)
            .append("kills", 0)
            .append("deaths", 0)
            .append("killstreak", 0)
            .append("highestKillstreak", 0)
            .append("balance", 200)
            .append("lives", 0)
            .append("spawnCredits", 0)
            .append("reclaimUsed", false);
    }
}
