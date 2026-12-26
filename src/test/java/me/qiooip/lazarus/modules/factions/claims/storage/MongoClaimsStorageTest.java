package me.qiooip.lazarus.modules.factions.claims.storage;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.BulkWriteOptions;
import com.mongodb.client.model.ReplaceOneModel;
import com.mongodb.client.model.WriteModel;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.api.ClaimsMongoCollections;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.storage.MongoClaimsStorage;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MongoClaimsStorageTest {

    private MongoCollection<Document> claimsRepo;
    private ClaimsMongoCollections collections;
    private RecordingClaimsScheduler scheduler;
    private MongoClaimsStorage storage;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        this.claimsRepo = mock(MongoCollection.class);
        this.collections = mock(ClaimsMongoCollections.class);
        when(this.collections.claims()).thenReturn(this.claimsRepo);
        this.scheduler = new RecordingClaimsScheduler();
        this.storage = new MongoClaimsStorage(this.collections, this.scheduler);
    }

    @Test
    void loadMapsDocumentsAnnouncesAndDoesNotRetainUnresolved() {
        UUID owner = UUID.randomUUID();
        ObjectId id = new ObjectId();
        Document document = new Document("_id", id)
            .append("ownerId", owner)
            .append("worldName", "world")
            .append("minX", 1)
            .append("maxX", 5)
            .append("minZ", 2)
            .append("maxZ", 6);
        MongoCursor<Document> cursor = this.stubCursor(document);

        ClaimsLoadResult result = this.storage.load();

        assertTrue(result.isAnnounceLoaded());
        assertFalse(result.retainsUnresolved());
        assertEquals(1, result.getClaims().size());
        Claim claim = result.getClaims().get(0);
        assertEquals(id, claim.getId());
        assertEquals(owner, claim.getOwnerId());
        assertEquals("world", claim.getWorldName());
        assertEquals(1, claim.getMinX());
        assertEquals(5, claim.getMaxX());
        assertEquals(2, claim.getMinZ());
        assertEquals(6, claim.getMaxZ());
        verify(cursor).close();
    }

    @Test
    void loadUnboxesMissingIntegerFieldsAsLegacy() {
        Document document = new Document("_id", new ObjectId())
            .append("ownerId", UUID.randomUUID())
            .append("worldName", "world");
        this.stubCursor(document);

        assertThrows(NullPointerException.class, () -> this.storage.load());
    }

    @Test
    void writeSkipsNullAndEmptyLists() {
        assertFalse(this.storage.write(null));
        assertFalse(this.storage.write(Collections.emptyList()));

        verifyNoInteractions(this.claimsRepo);
    }

    @Test
    void writeUpsertsDocumentsWithoutAssigningIdToNewClaims() {
        Claim claim = new Claim();
        claim.setOwnerId(UUID.randomUUID());
        claim.setWorldName("world");
        claim.setMinX(1);
        claim.setMaxX(5);
        claim.setMinZ(2);
        claim.setMaxZ(6);
        List<List<WriteModel<Document>>> captured = new ArrayList<>();

        doAnswer(invocation -> {
            List<WriteModel<Document>> models = invocation.getArgument(0);
            captured.add(new ArrayList<>(models));
            return null;
        }).when(this.claimsRepo).bulkWrite(anyList(), any(BulkWriteOptions.class));

        assertTrue(this.storage.write(Collections.singletonList(claim)));

        assertEquals(1, captured.size());
        assertEquals(1, captured.get(0).size());
        assertTrue(captured.get(0).get(0) instanceof ReplaceOneModel);
        assertNull(claim.getId());
        verify(this.claimsRepo).bulkWrite(anyList(), any(BulkWriteOptions.class));
    }

    @Test
    void deleteAllDropsCollection() {
        this.storage.deleteAll();

        verify(this.claimsRepo).drop();
    }

    @Test
    void onClaimRemoveSchedulesAsyncDeletionIteratingLiveListAtExecutionTime() {
        Claim claim = new Claim();
        List<Claim> live = new ArrayList<>(Collections.singletonList(claim));
        FactionClaimChangeEvent event = mock(FactionClaimChangeEvent.class);
        when(event.getClaims()).thenReturn(live);

        this.storage.onClaimRemove(event);
        assertEquals(1, this.scheduler.tasks.size());
        verifyNoInteractions(this.claimsRepo);

        this.scheduler.runAll();
        ArgumentCaptor<Bson> captor = ArgumentCaptor.forClass(Bson.class);
        verify(this.claimsRepo).deleteOne(captor.capture());
        assertTrue(captor.getValue().toString().contains("_id"));

        clearInvocations(this.claimsRepo);
        Claim second = new Claim();
        second.setId(new ObjectId());
        List<Claim> secondLive = new ArrayList<>(Collections.singletonList(second));
        FactionClaimChangeEvent secondEvent = mock(FactionClaimChangeEvent.class);
        when(secondEvent.getClaims()).thenReturn(secondLive);
        this.storage.onClaimRemove(secondEvent);
        secondLive.clear();
        this.scheduler.runAll();

        verifyNoInteractions(this.claimsRepo);
    }

    @Test
    void removeDeletesByClaimIdAtExecutionTime() {
        Claim claim = new Claim();
        ObjectId id = new ObjectId();
        claim.setId(id);
        List<Claim> live = new ArrayList<>(Collections.singletonList(claim));
        FactionClaimChangeEvent event = mock(FactionClaimChangeEvent.class);
        when(event.getClaims()).thenReturn(live);

        this.storage.onClaimRemove(event);
        this.scheduler.runAll();

        ArgumentCaptor<Bson> captor = ArgumentCaptor.forClass(Bson.class);
        verify(this.claimsRepo).deleteOne(captor.capture());
        assertTrue(captor.getValue().toString().contains(id.toString()));
    }

    @SuppressWarnings("unchecked")
    private MongoCursor<Document> stubCursor(Document... documents) {
        FindIterable<Document> iterable = mock(FindIterable.class);
        MongoCursor<Document> cursor = mock(MongoCursor.class);
        LinkedList<Document> remaining = new LinkedList<>(Arrays.asList(documents));
        when(this.claimsRepo.find()).thenReturn(iterable);
        when(iterable.iterator()).thenReturn(cursor);
        when(cursor.hasNext()).thenAnswer(invocation -> !remaining.isEmpty());
        when(cursor.next()).thenAnswer(invocation -> remaining.removeFirst());
        return cursor;
    }

    private static final class RecordingClaimsScheduler implements ClaimsScheduler {

        private final List<Runnable> tasks = new ArrayList<>();

        @Override
        public void async(Runnable runnable) {
            this.tasks.add(runnable);
        }

        private void runAll() {
            while(!this.tasks.isEmpty()) {
                this.tasks.remove(0).run();
            }
        }
    }
}
