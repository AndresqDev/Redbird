package me.qiooip.lazarus.modules.factions.storage;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.WriteModel;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.type.KothFaction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.modules.factions.api.FactionsLoadResult;
import me.qiooip.lazarus.modules.factions.api.FactionsLocations;
import me.qiooip.lazarus.modules.factions.api.FactionsMongoCollections;
import me.qiooip.lazarus.modules.factions.support.RecordingFactionsScheduler;
import org.bson.Document;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MongoFactionsStorageTest {

    private MongoCollection<Document> factionsRepo;
    private MongoCollection<Document> playersRepo;
    private FactionsMongoCollections collections;
    private FactionsLocations locations;
    private RecordingFactionsScheduler scheduler;
    private MongoFactionsStorage storage;
    private World world;
    private Location home;

    @BeforeEach
    void setUp() {
        this.factionsRepo = mock(MongoCollection.class);
        this.playersRepo = mock(MongoCollection.class);
        this.collections = mock(FactionsMongoCollections.class);
        when(this.collections.factions()).thenReturn(this.factionsRepo);
        when(this.collections.players()).thenReturn(this.playersRepo);
        this.locations = mock(FactionsLocations.class);
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.home = new Location(this.world, 1.5D, 64D, -2.5D, 90F, 10F);
        when(this.locations.locationToString(this.home)).thenReturn("world|1.5|64.0|-2.5|90.0|10.0");
        when(this.locations.stringToLocation("world|1.5|64.0|-2.5|90.0|10.0")).thenReturn(this.home);
        this.scheduler = new RecordingFactionsScheduler();
        this.storage = new MongoFactionsStorage(this.collections, this.locations, this.scheduler);
    }

    @Test
    void playerDocumentPreservesFieldsOrderAndRoundTripsWithoutClamp() {
        PlayerFaction faction = new PlayerFaction();
        UUID id = UUID.randomUUID();
        UUID ally = UUID.randomUUID();
        faction.setId(id);
        faction.setName("Team");
        faction.setDeathban(false);
        faction.setDtrOnLoad(9.75D);
        faction.setAnnouncement("hello");
        faction.setBalance(12);
        faction.setLives(3);
        faction.setPoints(5);
        faction.setKills(7);
        faction.setKothsCapped(2);
        faction.setHome(this.home);
        faction.setOpen(true);
        faction.setAutoRevive(true);
        faction.setFriendlyFire(true);
        faction.setAllies(new ArrayList<>(Arrays.asList(ally)));

        Document document = MongoFactionDocuments.playerToDocument(faction, this.locations);

        assertEquals(Arrays.asList("_id", "name", "deathban", "dtr", "announcement", "balance", "lives",
            "points", "kills", "kothsCapped", "home", "open", "autoRevive", "friendlyFire", "allies"),
            new ArrayList<>(document.keySet()));
        assertNull(document.getString("type"));
        assertEquals(id, document.get("_id"));
        assertEquals("Team", document.getString("name"));
        assertFalse(document.getBoolean("deathban"));
        assertEquals(9.75D, document.getDouble("dtr"));
        assertEquals("hello", document.getString("announcement"));
        assertEquals(12, document.getInteger("balance"));
        assertEquals(3, document.getInteger("lives"));
        assertEquals(5, document.getInteger("points"));
        assertEquals(7, document.getInteger("kills"));
        assertEquals(2, document.getInteger("kothsCapped"));
        assertEquals(this.home, this.locations.stringToLocation(document.getString("home")));
        assertTrue(document.getBoolean("open"));
        assertTrue(document.getBoolean("autoRevive"));
        assertTrue(document.getBoolean("friendlyFire"));
        assertEquals(Arrays.asList(ally), document.get("allies"));

        Faction decoded = MongoFactionDocuments.fromDocument(document, this.locations);
        PlayerFaction loaded = assertInstanceOf(PlayerFaction.class, decoded);
        assertEquals(id, loaded.getId());
        assertEquals("Team", loaded.getName());
        assertFalse(loaded.isDeathban());
        assertEquals(9.75D, loaded.getDtr());
        assertEquals("hello", loaded.getAnnouncement());
        assertEquals(12, loaded.getBalance());
        assertEquals(3, loaded.getLives());
        assertEquals(5, loaded.getPoints());
        assertEquals(7, loaded.getKills());
        assertEquals(2, loaded.getKothsCapped());
        assertEquals(this.home, loaded.getHome());
        assertTrue(loaded.isOpen());
        assertTrue(loaded.isAutoRevive());
        assertTrue(loaded.isFriendlyFire());
        assertEquals(Arrays.asList(ally), loaded.getAllies());
    }

    @Test
    void systemDocumentIncludesTypeAndStoresColorWithAmpersandAndRoundTrips() {
        KothFaction faction = new KothFaction("Koth");
        UUID id = UUID.randomUUID();
        faction.setId(id);
        faction.setDeathban(true);
        faction.setSafezone(false);
        faction.setEnderpearls(false);
        faction.setAbilities(false);
        faction.setColor("§9§l");

        Document document = MongoFactionDocuments.systemToDocument(faction);

        assertEquals(Arrays.asList("_id", "type", "name", "deathban", "safezone", "enderpearls", "abilities",
            "color"), new ArrayList<>(document.keySet()));
        assertEquals("KothFaction", document.getString("type"));
        assertEquals("&9&l", document.getString("color"));

        Faction decoded = MongoFactionDocuments.fromDocument(document, this.locations);
        KothFaction loaded = assertInstanceOf(KothFaction.class, decoded);
        assertEquals(id, loaded.getId());
        assertEquals("Koth", loaded.getName());
        assertTrue(loaded.isDeathban());
        assertFalse(loaded.isSafezone());
        assertFalse(loaded.isEnderpearls());
        assertFalse(loaded.isAbilities());
        assertEquals("§9§l", loaded.getColor());
    }

    @Test
    void spawnDocumentRoundTripsThroughNoArgConstructor() {
        SpawnFaction faction = new SpawnFaction();
        faction.setId(UUID.randomUUID());
        faction.setDeathban(false);
        faction.setSafezone(true);

        Document document = MongoFactionDocuments.systemToDocument(faction);
        Faction decoded = MongoFactionDocuments.fromDocument(document, this.locations);

        assertInstanceOf(SpawnFaction.class, decoded);
        assertEquals(faction.getId(), decoded.getId());
        assertEquals("Spawn", decoded.getName());
        assertFalse(decoded.isDeathban());
        assertTrue(decoded.isSafezone());
    }

    @Test
    void playerDocumentForFactionPlayerRoundTrips() {
        FactionPlayer factionPlayer = new FactionPlayer();
        UUID uuid = UUID.randomUUID();
        UUID factionId = UUID.randomUUID();
        factionPlayer.setUuid(uuid);
        factionPlayer.setFactionId(factionId);
        factionPlayer.setRole(Role.CO_LEADER);
        factionPlayer.setChatType(ChatType.ALLY);

        Document document = MongoFactionDocuments.playerToDocument(factionPlayer);
        assertEquals(Arrays.asList("_id", "factionId", "role", "chatType"), new ArrayList<>(document.keySet()));

        FactionPlayer loaded = MongoFactionDocuments.playerFromDocument(document);
        assertEquals(uuid, loaded.getUuid());
        assertEquals(factionId, loaded.getFactionId());
        assertEquals(Role.CO_LEADER, loaded.getRole());
        assertEquals(ChatType.ALLY, loaded.getChatType());
    }

    @Test
    void loadFactionsReadsCursorClosesItAndAnnouncesLoaded() {
        PlayerFaction faction = new PlayerFaction();
        UUID id = UUID.randomUUID();
        faction.setId(id);
        faction.setName("Team");
        faction.setDtrOnLoad(1.5D);
        faction.setBalance(0);
        faction.setLives(0);
        faction.setPoints(0);
        faction.setKills(0);
        faction.setKothsCapped(0);
        faction.setAllies(new ArrayList<>());
        Document document = MongoFactionDocuments.playerToDocument(faction, this.locations);
        MongoCursor<Document> cursor = this.stubCursor(this.factionsRepo, document);

        FactionsLoadResult<Faction> result = this.storage.loadFactions();

        assertTrue(result.isAnnounceLoaded());
        assertFalse(result.retainsEntriesWithoutFaction());
        assertEquals(1, result.getEntries().size());
        PlayerFaction loaded = assertInstanceOf(PlayerFaction.class, result.getEntries().get(id));
        assertEquals("Team", loaded.getName());
        assertEquals(1.5D, loaded.getDtr());
        verify(cursor).close();
    }

    @Test
    void loadPlayersReadsCursorAndAnnouncesLoaded() {
        FactionPlayer factionPlayer = new FactionPlayer();
        UUID uuid = UUID.randomUUID();
        UUID factionId = UUID.randomUUID();
        factionPlayer.setUuid(uuid);
        factionPlayer.setFactionId(factionId);
        factionPlayer.setRole(Role.LEADER);
        factionPlayer.setChatType(ChatType.PUBLIC);
        Document document = MongoFactionDocuments.playerToDocument(factionPlayer);
        MongoCursor<Document> cursor = this.stubCursor(this.playersRepo, document);

        FactionsLoadResult<FactionPlayer> result = this.storage.loadPlayers();

        assertTrue(result.isAnnounceLoaded());
        assertFalse(result.retainsEntriesWithoutFaction());
        assertEquals(1, result.getEntries().size());
        FactionPlayer loaded = result.getEntries().get(uuid);
        assertEquals(factionId, loaded.getFactionId());
        assertEquals(Role.LEADER, loaded.getRole());
        assertEquals(ChatType.PUBLIC, loaded.getChatType());
        verify(cursor).close();
    }

    @Test
    void writeFactionsSkipsNullAndEmptyMaps() {
        assertFalse(this.storage.writeFactions(null));
        assertFalse(this.storage.writeFactions(new HashMap<>()));

        verifyNoInteractions(this.factionsRepo);
    }

    @Test
    void writeFactionsBulkWritesUpsertsForNonEmptyMap() {
        Map<UUID, Faction> factions = new HashMap<>();
        PlayerFaction playerFaction = new PlayerFaction();
        UUID playerFactionId = UUID.randomUUID();
        playerFaction.setId(playerFactionId);
        playerFaction.setName("Team");
        playerFaction.setAllies(new ArrayList<>());
        factions.put(playerFactionId, playerFaction);
        SpawnFaction spawnFaction = new SpawnFaction();
        UUID spawnId = UUID.randomUUID();
        spawnFaction.setId(spawnId);
        factions.put(spawnId, spawnFaction);
        List<List<WriteModel<Document>>> captured = new ArrayList<>();

        doAnswer(invocation -> {
            List<WriteModel<Document>> models = invocation.getArgument(0);
            captured.add(new ArrayList<>(models));
            return null;
        }).when(this.factionsRepo).bulkWrite(anyList(), any(BulkWriteOptions.class));

        assertTrue(this.storage.writeFactions(factions));
        assertEquals(1, captured.size());
        assertEquals(2, captured.get(0).size());
        assertTrue(captured.get(0).get(0) instanceof ReplaceOneModel);
        assertTrue(captured.get(0).get(1) instanceof ReplaceOneModel);
        verify(this.factionsRepo).bulkWrite(anyList(), any(BulkWriteOptions.class));
    }

    @Test
    void writePlayersSkipsEmptyAndBulkWritesNonEmpty() {
        assertFalse(this.storage.writePlayers(null));
        assertFalse(this.storage.writePlayers(new HashMap<>()));

        FactionPlayer factionPlayer = new FactionPlayer();
        UUID uuid = UUID.randomUUID();
        factionPlayer.setUuid(uuid);
        factionPlayer.setFactionId(UUID.randomUUID());
        factionPlayer.setRole(Role.MEMBER);
        factionPlayer.setChatType(ChatType.PUBLIC);
        Map<UUID, FactionPlayer> players = new HashMap<>();
        players.put(uuid, factionPlayer);
        List<List<WriteModel<Document>>> captured = new ArrayList<>();

        doAnswer(invocation -> {
            List<WriteModel<Document>> models = invocation.getArgument(0);
            captured.add(new ArrayList<>(models));
            return null;
        }).when(this.playersRepo).bulkWrite(anyList(), any(BulkWriteOptions.class));

        assertTrue(this.storage.writePlayers(players));
        assertEquals(1, captured.size());
        assertEquals(1, captured.get(0).size());
        assertTrue(captured.get(0).get(0) instanceof ReplaceOneModel);
    }

    @Test
    void deletesDropBothCollections() {
        this.storage.deletePlayers();
        this.storage.deleteFactions();

        verify(this.playersRepo).drop();
        verify(this.factionsRepo).drop();
    }

    @Test
    void disbandSchedulesSingleAsyncTaskDeletingMembersAtExecutionTimeAndFaction() {
        PlayerFaction faction = new PlayerFaction();
        UUID factionId = UUID.randomUUID();
        faction.setId(factionId);
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        FactionPlayer firstMember = new FactionPlayer();
        firstMember.setUuid(first);
        faction.addMember(firstMember);

        this.storage.onFactionDisband(faction);

        assertEquals(1, this.scheduler.asyncTasks.size());
        verifyNoInteractions(this.playersRepo);
        verifyNoInteractions(this.factionsRepo);

        FactionPlayer secondMember = new FactionPlayer();
        secondMember.setUuid(second);
        faction.addMember(secondMember);
        this.scheduler.runAsync();

        verify(this.playersRepo).deleteOne(argThat(filter -> filter.toString().contains(first.toString())));
        verify(this.playersRepo).deleteOne(argThat(filter -> filter.toString().contains(second.toString())));
        verify(this.factionsRepo).deleteOne(argThat(filter -> filter.toString().contains(factionId.toString())));
    }

    @Test
    void disbandOfSystemFactionOnlyDeletesFactionDocument() {
        SpawnFaction faction = new SpawnFaction();
        UUID factionId = UUID.randomUUID();
        faction.setId(factionId);

        this.storage.onFactionDisband(faction);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        verify(this.factionsRepo).deleteOne(argThat(filter -> filter.toString().contains(factionId.toString())));
        verify(this.playersRepo, never()).deleteOne(any());
    }

    @Test
    void playerLeaveSchedulesAsyncPlayerDocumentDeletion() {
        FactionPlayer factionPlayer = new FactionPlayer();
        UUID uuid = UUID.randomUUID();
        factionPlayer.setUuid(uuid);

        this.storage.onPlayerLeave(factionPlayer);
        assertEquals(1, this.scheduler.asyncTasks.size());
        verifyNoInteractions(this.playersRepo);

        this.scheduler.runAsync();
        verify(this.playersRepo, times(1)).deleteOne(argThat(filter -> filter.toString().contains(uuid.toString())));
    }

    @Test
    void missingDocumentFieldsThrowNpeOnUnboxing() {
        assertThrows(NullPointerException.class, () -> MongoFactionDocuments.fromDocument(
            new Document("_id", UUID.randomUUID()), this.locations));
    }

    @SuppressWarnings("unchecked")
    private MongoCursor<Document> stubCursor(MongoCollection<Document> collection, Document... documents) {
        FindIterable<Document> iterable = mock(FindIterable.class);
        MongoCursor<Document> cursor = mock(MongoCursor.class);
        LinkedList<Document> remaining = new LinkedList<>(Arrays.asList(documents));
        when(collection.find()).thenReturn(iterable);
        when(iterable.iterator()).thenReturn(cursor);
        when(cursor.hasNext()).thenAnswer(invocation -> !remaining.isEmpty());
        when(cursor.next()).thenAnswer(invocation -> remaining.removeFirst());
        return cursor;
    }
}
