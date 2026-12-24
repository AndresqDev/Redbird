package me.qiooip.lazarus.modules.profiles.bukkit;

import me.qiooip.lazarus.modules.profiles.storage.ProfileLookup;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileEvents;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileFactory;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileLog;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileMessages;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileStore;
import me.qiooip.lazarus.modules.profiles.support.ProfileTestSupport;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilesServiceTest {

    private FakeProfileStore store;
    private FakeProfileFactory factory;
    private FakeProfileEvents events;
    private FakeProfileMessages messages;
    private FakeProfileLog log;
    private List<OfflinePlayer> online;
    private List<Runnable> async;
    private ProfilesService service;

    @BeforeEach
    void setUp() {
        this.store = new FakeProfileStore();
        this.factory = new FakeProfileFactory();
        this.events = new FakeProfileEvents();
        this.messages = new FakeProfileMessages();
        this.log = new FakeProfileLog();
        this.online = new ArrayList<>();
        this.async = new ArrayList<>();
        this.service = new ProfilesService(this.store, this.factory, this.events, this.messages,
            this.log, () -> ProfileTestSupport.asPlayers(this.online), this.async::add);
    }

    @Test
    void missingLoginUsesFactoryCachesInstanceAndAllowsPreLogin() {
        UUID uuid = UUID.randomUUID();
        AsyncPlayerPreLoginEvent event = new AsyncPlayerPreLoginEvent("Alice", null, uuid);

        this.service.handleAsyncPlayerPreLogin(event);

        assertEquals(Result.ALLOWED, event.getLoginResult());
        assertEquals("", event.getKickMessage());
        assertEquals(Arrays.asList(uuid + ":Alice"), this.factory.created);
        assertEquals(1, this.store.findCalls);
        assertEquals(0, this.events.calls);
        assertEquals(0, this.log.deletedCounts.size());
        assertTrue(this.async.isEmpty());
        Userdata created = this.factory.lastCreated;
        assertNotNull(created);
        assertSame(created, this.service.getUserdata(uuid));
        assertEquals(200, created.getBalance());
        assertTrue(created.getSettings().isFoundOre());
        assertTrue(created.getIgnoring().isEmpty());
        assertTrue(created.getKitDelays().isEmpty());
    }

    @Test
    void existingLoginCachesProfileAndFiresUsernameChangeOnlyOnRename() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Old");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));

        this.service.loadForLogin(uuid, "New");

        assertSame(stored, this.service.getUserdata(uuid));
        assertEquals("New", stored.getName());
        assertEquals(1, this.events.calls);
        assertSame(stored, this.events.userdata.get(0));
        assertEquals("New", this.events.newNames.get(0));
        assertEquals(1, this.store.findCalls);
        assertTrue(this.factory.created.isEmpty());

        this.service.loadForLogin(uuid, "Other");

        assertEquals(1, this.store.findCalls);
        assertEquals(1, this.events.calls);
        assertEquals("New", stored.getName());
        assertSame(stored, this.service.getUserdata(uuid));
    }

    @Test
    void existingLoginWithSameNameDoesNotFireUsernameChange() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Same");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));

        this.service.loadForLogin(uuid, "Same");

        assertSame(stored, this.service.getUserdata(uuid));
        assertEquals("Same", stored.getName());
        assertEquals(0, this.events.calls);
        assertEquals(1, this.store.findCalls);
    }

    @Test
    void unreadableLoginLeavesNoEntryAndDisallowsPreLogin() {
        UUID uuid = UUID.randomUUID();
        this.store.lookups.put(uuid, ProfileLookup.unreadable());
        this.messages.message = "&cbroken profile";
        AsyncPlayerPreLoginEvent event = new AsyncPlayerPreLoginEvent("Alice", null, uuid);

        this.service.handleAsyncPlayerPreLogin(event);

        assertEquals(Result.KICK_OTHER, event.getLoginResult());
        assertEquals("&cbroken profile", event.getKickMessage());
        assertEquals(1, this.messages.calls);
        assertNull(this.service.getUserdata(uuid));
        assertTrue(this.factory.created.isEmpty());
        assertEquals(0, this.events.calls);
        assertEquals(1, this.store.findCalls);
        assertTrue(this.async.isEmpty());
    }

    @Test
    void missingLoginSecondAttemptRemainsIdempotentAfterCaching() {
        UUID uuid = UUID.randomUUID();
        AsyncPlayerPreLoginEvent first = new AsyncPlayerPreLoginEvent("Alice", null, uuid);
        this.service.handleAsyncPlayerPreLogin(first);
        Userdata created = this.factory.lastCreated;

        AsyncPlayerPreLoginEvent second = new AsyncPlayerPreLoginEvent("Alice", null, uuid);
        this.service.handleAsyncPlayerPreLogin(second);

        assertEquals(Result.ALLOWED, second.getLoginResult());
        assertEquals(1, this.store.findCalls);
        assertEquals(1, this.factory.created.size());
        assertSame(created, this.service.getUserdata(uuid));
    }

    @Test
    void offlineLookupLoadsAndCachesWithoutUsernameChangeOrFactory() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Stored");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));

        Userdata loaded = this.service.getUserdata(ProfileTestSupport.offlinePlayer(uuid, "Different"));

        assertSame(stored, loaded);
        assertSame(stored, this.service.getUserdata(uuid));
        assertEquals(1, this.store.findCalls);
        assertEquals(0, this.events.calls);
        assertTrue(this.factory.created.isEmpty());
        assertEquals("Stored", stored.getName());

        Userdata second = this.service.getUserdata(ProfileTestSupport.offlinePlayer(uuid, "Other"));
        assertSame(stored, second);
        assertEquals(1, this.store.findCalls);
        assertEquals(0, this.events.calls);
    }

    @Test
    void offlineLookupReturnsNullForMissingAndUnreadableWithoutCachingOrFactory() {
        UUID missing = UUID.randomUUID();
        UUID unreadable = UUID.randomUUID();
        this.store.lookups.put(missing, ProfileLookup.missing());
        this.store.lookups.put(unreadable, ProfileLookup.unreadable());

        assertNull(this.service.getUserdata(ProfileTestSupport.offlinePlayer(missing, "Missing")));
        assertNull(this.service.getUserdata(ProfileTestSupport.offlinePlayer(unreadable, "Broken")));
        assertEquals(2, this.store.findCalls);
        assertTrue(this.factory.created.isEmpty());
        assertEquals(0, this.events.calls);
        assertNull(this.service.getUserdata(missing));
        assertNull(this.service.getUserdata(unreadable));
    }

    @Test
    void playerLookupReadsMemoryOnlyAndDoesNotQueryStore() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Alice");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));

        Userdata data = this.service.getUserdata(uuid);

        assertNull(data);
        assertEquals(0, this.store.findCalls);
        assertTrue(this.factory.created.isEmpty());
    }

    @Test
    void saveUserdataByUuidWritesThenRemovesOnlyWhenRequested() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Alice");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));
        this.service.loadForLogin(uuid, "Alice");

        this.service.saveUserdata(uuid, false);

        assertEquals(1, this.store.saves.size());
        assertSame(uuid, this.store.saves.get(0).uuid);
        assertSame(stored, this.store.saves.get(0).userdata);
        assertSame(stored, this.service.getUserdata(uuid));

        this.service.saveUserdata(uuid, true);

        assertEquals(2, this.store.saves.size());
        assertSame(stored, this.store.saves.get(1).userdata);
        assertNull(this.service.getUserdata(uuid));

        UUID missing = UUID.randomUUID();
        this.service.saveUserdata(missing, true);
        assertEquals(2, this.store.saves.size());
        assertNull(this.service.getUserdata(missing));
    }

    @Test
    void saveUserdataInstanceDoesNotChangeCacheAndIgnoresNull() {
        UUID cachedId = UUID.randomUUID();
        Userdata cached = ProfileTestSupport.newUserdata(cachedId, "Cached");
        this.store.lookups.put(cachedId, ProfileLookup.read(cached));
        this.service.loadForLogin(cachedId, "Cached");

        UUID separateId = UUID.randomUUID();
        Userdata separate = ProfileTestSupport.newUserdata(separateId, "Separate");

        this.service.saveUserdata(separate);
        this.service.saveUserdata(null);

        assertEquals(1, this.store.saves.size());
        assertSame(separateId, this.store.saves.get(0).uuid);
        assertSame(separate, this.store.saves.get(0).userdata);
        assertSame(cached, this.service.getUserdata(cachedId));
        assertNull(this.service.getUserdata(separateId));
    }

    @Test
    void quitPurgesExpiredKitDelaysThenQueuesAsyncSaveRemoval() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Alice");
        long now = System.currentTimeMillis();
        Map<String, Long> delays = new HashMap<>();
        delays.put("expired", now - 60000L);
        delays.put("future", now + 60000L);
        delays.put("permanent", -1L);
        delays.put("epoch", 0L);
        stored.setKitDelays(delays);
        this.store.lookups.put(uuid, ProfileLookup.read(stored));
        this.service.loadForLogin(uuid, "Alice");

        this.service.handlePlayerQuit(uuid);

        assertEquals(new HashSet<>(Arrays.asList("future", "permanent")), stored.getKitDelays().keySet());
        assertEquals(1, this.async.size());
        assertTrue(this.store.saves.isEmpty());
        assertSame(stored, this.service.getUserdata(uuid));

        this.async.get(0).run();

        assertEquals(1, this.store.saves.size());
        assertSame(uuid, this.store.saves.get(0).uuid);
        assertSame(stored, this.store.saves.get(0).userdata);
        assertNull(this.service.getUserdata(uuid));
    }

    @Test
    void quitWithoutLoadedProfileThrowsBeforeQueueingAnything() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Alice");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));
        assertThrows(NullPointerException.class, () -> this.service.handlePlayerQuit(uuid));

        assertEquals(0, this.store.findCalls);
        assertTrue(this.async.isEmpty());
        assertTrue(this.store.saves.isEmpty());
    }

    @Test
    void rejoinBeforeQueuedQuitSaveSharesEntryUntilSaveRemovesIt() {
        UUID uuid = UUID.randomUUID();
        Userdata stored = ProfileTestSupport.newUserdata(uuid, "Alice");
        this.store.lookups.put(uuid, ProfileLookup.read(stored));
        this.service.loadForLogin(uuid, "Alice");

        this.service.handlePlayerQuit(uuid);
        this.service.loadForLogin(uuid, "Alice");

        assertEquals(1, this.store.findCalls);
        assertEquals(1, this.async.size());
        assertTrue(this.factory.created.isEmpty());
        assertSame(stored, this.service.getUserdata(uuid));
        assertTrue(this.store.saves.isEmpty());

        this.async.get(0).run();

        assertEquals(1, this.store.saves.size());
        assertSame(stored, this.store.saves.get(0).userdata);
        assertNull(this.service.getUserdata(uuid));
    }

    @Test
    void disableSavesAllEntriesWithoutRemovalThenClearsCache() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        Userdata first = ProfileTestSupport.newUserdata(firstId, "First");
        Userdata second = ProfileTestSupport.newUserdata(secondId, "Second");
        this.store.lookups.put(firstId, ProfileLookup.read(first));
        this.store.lookups.put(secondId, ProfileLookup.read(second));
        this.service.loadForLogin(firstId, "First");
        this.service.loadForLogin(secondId, "Second");

        this.service.disable();

        assertEquals(2, this.store.saves.size());
        Map<UUID, Userdata> saved = new HashMap<>();
        for(FakeProfileStore.SavedProfile profile : this.store.saves) {
            saved.put(profile.uuid, profile.userdata);
        }
        Set<UUID> expectedIds = new HashSet<>(Arrays.asList(firstId, secondId));
        assertEquals(expectedIds, saved.keySet());
        assertSame(first, saved.get(firstId));
        assertSame(second, saved.get(secondId));
        assertNull(this.service.getUserdata(firstId));
        assertNull(this.service.getUserdata(secondId));

        this.service.disable();

        assertEquals(2, this.store.saves.size());
    }

    @Test
    void deleteAllClearsStoreAndCacheLogsOldCountAndRecreatesOnlinePlayers() {
        UUID onlineId = UUID.randomUUID();
        UUID offlineId = UUID.randomUUID();
        Userdata oldOnline = ProfileTestSupport.newUserdata(onlineId, "Online");
        Userdata oldOffline = ProfileTestSupport.newUserdata(offlineId, "Offline");
        this.store.lookups.put(onlineId, ProfileLookup.read(oldOnline));
        this.store.lookups.put(offlineId, ProfileLookup.read(oldOffline));
        this.service.loadForLogin(onlineId, "Online");
        this.service.loadForLogin(offlineId, "Offline");
        this.online.add(ProfileTestSupport.offlinePlayer(onlineId, "Online"));

        this.service.deleteAllUserdata();

        assertEquals(1, this.store.deleteAllCalls);
        assertEquals(Arrays.asList(2), this.log.deletedCounts);
        assertNull(this.service.getUserdata(offlineId));
        Userdata recreated = this.service.getUserdata(onlineId);
        assertNotNull(recreated);
        assertTrue(recreated != oldOnline);
        assertEquals(onlineId, recreated.getUuid());
        assertEquals("Online", recreated.getName());
        assertSame(this.factory.lastCreated, recreated);
        assertEquals(Arrays.asList(onlineId + ":Online"), this.factory.created);
        assertEquals(0, this.events.calls);
        assertTrue(this.async.isEmpty());
    }

    @Test
    void loadOnlinePlayersLoadsEveryOnlinePlayerInCollectionOrder() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        Userdata secondStored = ProfileTestSupport.newUserdata(secondId, "OldName");
        this.store.lookups.put(firstId, ProfileLookup.missing());
        this.store.lookups.put(secondId, ProfileLookup.read(secondStored));
        this.online.add(ProfileTestSupport.offlinePlayer(firstId, "First"));
        this.online.add(ProfileTestSupport.offlinePlayer(secondId, "NewName"));

        this.service.loadOnlinePlayers();

        assertNotNull(this.service.getUserdata(firstId));
        assertSame(secondStored, this.service.getUserdata(secondId));
        assertEquals("NewName", secondStored.getName());
        assertEquals(2, this.store.findCalls);
        assertEquals(Arrays.asList(firstId + ":First"), this.factory.created);
        assertEquals(1, this.events.calls);
        assertEquals("NewName", this.events.newNames.get(0));
    }
}
