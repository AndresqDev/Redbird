package me.qiooip.lazarus.modules.profiles;

import me.qiooip.lazarus.core.Core;
import me.qiooip.lazarus.modules.profiles.bukkit.ProfilesListener;
import me.qiooip.lazarus.modules.profiles.storage.ProfileLookup;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileEvents;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileFactory;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileLog;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileMessages;
import me.qiooip.lazarus.modules.profiles.support.FakeProfileStore;
import me.qiooip.lazarus.modules.profiles.support.ProfileTestSupport;
import me.qiooip.lazarus.modules.profiles.support.RecordingListenerRegistrar;
import me.qiooip.lazarus.userdata.Userdata;
import org.bukkit.OfflinePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProfilesModuleTest {

    private FakeProfileStore store;
    private FakeProfileFactory factory;
    private FakeProfileEvents events;
    private FakeProfileMessages messages;
    private FakeProfileLog log;
    private List<OfflinePlayer> online;
    private List<Runnable> async;
    private RecordingListenerRegistrar listeners;
    private ProfilesModule module;

    @BeforeEach
    void setUp() {
        this.store = new FakeProfileStore();
        this.factory = new FakeProfileFactory();
        this.events = new FakeProfileEvents();
        this.messages = new FakeProfileMessages();
        this.log = new FakeProfileLog();
        this.online = new ArrayList<>();
        this.async = new ArrayList<>();
        this.listeners = new RecordingListenerRegistrar();
        this.module = this.newModule();
    }

    @Test
    void startLoadsOnlinePlayersBeforeRegisteringListenerAndStopSavesThenUnregisters() {
        UUID uuid = UUID.randomUUID();
        this.online.add(ProfileTestSupport.offlinePlayer(uuid, "Alice"));
        this.store.lookups.put(uuid, ProfileLookup.missing());
        int[] findCallsAtRegister = {-1};
        this.listeners.beforeRegister = () -> findCallsAtRegister[0] = this.store.findCalls;

        this.module.start();

        assertEquals(1, findCallsAtRegister[0]);

        assertEquals("profiles", this.module.name());
        assertEquals(Arrays.asList(uuid + ":Alice"), this.factory.created);
        assertEquals(1, this.listeners.registered.size());
        assertTrue(this.listeners.registered.get(0) instanceof ProfilesListener);
        Userdata loaded = this.module.getUserdata(uuid);
        assertNotNull(loaded);
        assertSame(this.factory.lastCreated, loaded);
        assertEquals(1, this.store.trace.size());
        assertTrue(this.store.trace.get(0).startsWith("find:"));
        assertEquals(Arrays.asList("register"), this.listeners.trace);
        assertTrue(this.store.saves.isEmpty());

        this.module.stop();

        assertEquals(1, this.store.saves.size());
        assertSame(uuid, this.store.saves.get(0).uuid);
        assertSame(loaded, this.store.saves.get(0).userdata);
        assertEquals(1, this.listeners.unregistered.size());
        assertSame(this.listeners.registered.get(0), this.listeners.unregistered.get(0));
        assertNull(this.module.getUserdata(uuid));

        this.module.stop();

        assertEquals(1, this.store.saves.size());
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void onlineLoadFailureDuringCoreStartRollsBackLoadedEntriesWithoutRegisteringListener() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        this.online.add(ProfileTestSupport.offlinePlayer(firstId, "First"));
        this.online.add(ProfileTestSupport.offlinePlayer(secondId, "Second"));
        this.store.lookups.put(firstId, ProfileLookup.missing());
        this.store.failingFinds.add(secondId);
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(this.module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(1, this.store.saves.size());
        assertSame(firstId, this.store.saves.get(0).uuid);
        assertNull(this.module.getUserdata(firstId));
        assertNull(this.module.getUserdata(secondId));
        assertThrows(IllegalStateException.class, () -> core.register(this.newModule()));
    }

    @Test
    void listenerRegistrationFailureRollsBackLoadedEntriesAndClearsListenerState() {
        UUID uuid = UUID.randomUUID();
        this.online.add(ProfileTestSupport.offlinePlayer(uuid, "Alice"));
        this.store.lookups.put(uuid, ProfileLookup.missing());
        this.listeners.failOnRegister = true;
        Core core = new Core(Logger.getAnonymousLogger());
        core.register(this.module);

        assertThrows(IllegalStateException.class, core::start);

        assertTrue(this.listeners.registered.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
        assertEquals(Arrays.asList("register"), this.listeners.trace);
        assertEquals(1, this.store.saves.size());
        assertSame(uuid, this.store.saves.get(0).uuid);
        assertNull(this.module.getUserdata(uuid));

        this.module.stop();

        assertEquals(1, this.store.saves.size());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void stopOnFreshModuleIsNoOp() {
        this.module.stop();

        assertTrue(this.store.saves.isEmpty());
        assertTrue(this.listeners.unregistered.isEmpty());
    }

    @Test
    void moduleDelegatesProfilesApiCallsToService() {
        UUID uuid = UUID.randomUUID();
        Userdata data = ProfileTestSupport.newUserdata(uuid, "Alice");
        this.store.lookups.put(uuid, ProfileLookup.read(data));
        this.online.add(ProfileTestSupport.offlinePlayer(uuid, "Alice"));
        this.module.start();

        assertSame(data, this.module.getUserdata(uuid));

        this.module.saveUserdata(uuid, false);
        assertEquals(1, this.store.saves.size());
        assertSame(data, this.module.getUserdata(uuid));

        Userdata additional = ProfileTestSupport.newUserdata(UUID.randomUUID(), "Other");
        this.module.saveUserdata(additional);
        assertEquals(2, this.store.saves.size());
        assertSame(additional, this.store.saves.get(1).userdata);

        this.module.saveUserdata(uuid, true);
        assertNull(this.module.getUserdata(uuid));
        assertEquals(3, this.store.saves.size());

        this.module.deleteAllUserdata();
        assertEquals(1, this.store.deleteAllCalls);
        assertEquals(Arrays.asList(0), this.log.deletedCounts);
        assertNull(this.module.getUserdata(additional.getUuid()));
        assertNotNull(this.module.getUserdata(uuid));
        assertTrue(this.module.getUserdata(uuid) != data);
    }

    private ProfilesModule newModule() {
        return new ProfilesModule(this.store, this.factory, this.events, this.messages, this.log,
            () -> ProfileTestSupport.asPlayers(this.online), this.async::add, this.listeners);
    }
}
