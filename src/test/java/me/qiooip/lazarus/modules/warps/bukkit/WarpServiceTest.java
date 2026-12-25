package me.qiooip.lazarus.modules.warps.bukkit;

import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.support.FakeWarpFormatter;
import me.qiooip.lazarus.modules.warps.support.FakeWarpMessages;
import me.qiooip.lazarus.modules.warps.support.FakeWarpStorage;
import me.qiooip.lazarus.modules.warps.support.TestConsoleSender;
import org.bukkit.Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WarpServiceTest {

    private FakeWarpStorage storage;
    private FakeWarpMessages messages;
    private FakeWarpFormatter formatter;
    private WarpService service;

    @BeforeEach
    void setUp() {
        this.storage = new FakeWarpStorage();
        this.messages = new FakeWarpMessages();
        this.formatter = new FakeWarpFormatter();
        this.service = new WarpService(this.storage, this.messages, this.formatter);
    }

    private static Location location(double x, double y, double z) {
        return new Location(null, x, y, z);
    }

    @Test
    void startLoadsEntriesInCaseInsensitiveTreeAndIgnoresDuplicateNames() {
        Location first = location(1, 2, 3);
        Location second = location(4, 5, 6);
        Location duplicate = location(7, 8, 9);
        this.storage.entries = Arrays.asList(
            new WarpEntry("Spawn", first),
            new WarpEntry("FFA", second),
            new WarpEntry("spawn", duplicate));

        this.service.start();

        assertEquals(1, this.storage.loadCalls);
        assertSame(first, this.service.getWarp("spawn"));
        assertSame(first, this.service.getWarp("SPAWN"));
        assertSame(second, this.service.getWarp("ffa"));
        assertNull(this.service.getWarp("missing"));
        assertEquals(Arrays.asList("FFA", "Spawn"), new ArrayList<>(this.service.getWarpNames()));

        this.service.stop();

        assertEquals(1, this.storage.saveCalls);
        assertEquals(2, this.storage.saved.size());
        assertSame(first, this.storage.saved.get("Spawn"));
        assertSame(second, this.storage.saved.get("FFA"));
        assertTrue(this.service.getWarpNames().isEmpty());
        assertNull(this.service.getWarp("spawn"));
    }

    @Test
    void stopBeforeStartAndRepeatedStopDoNotSave() {
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);

        this.service.start();
        this.service.stop();
        this.service.stop();

        assertEquals(1, this.storage.saveCalls);
    }

    @Test
    void loadFailurePropagatesWithoutMarkingStartedAndStopDoesNotSave() {
        this.storage.loadFailure = new IllegalStateException("load failed");

        assertThrows(IllegalStateException.class, this.service::start);
        this.service.stop();

        assertEquals(1, this.storage.loadCalls);
        assertEquals(0, this.storage.saveCalls);
        assertTrue(this.service.getWarpNames().isEmpty());
    }

    @Test
    void saveFailureStillClearsWarpsAndPropagates() {
        Location spawn = location(1, 2, 3);
        this.storage.entries = Collections.singletonList(new WarpEntry("Spawn", spawn));
        this.service.start();
        this.storage.saveFailure = new IllegalStateException("save failed");

        assertThrows(IllegalStateException.class, this.service::stop);

        assertTrue(this.service.getWarpNames().isEmpty());
        this.storage.saveFailure = null;
        this.service.stop();
        assertEquals(0, this.storage.saveCalls);
    }

    @Test
    void addAndDeleteWarpAreCaseInsensitiveAndAllowNullLocations() {
        this.service.start();
        Location spawn = location(1, 2, 3);

        assertTrue(this.service.addWarp("Spawn", null));
        assertFalse(this.service.addWarp("spawn", spawn));
        assertEquals(Collections.singletonList("Spawn"), new ArrayList<>(this.service.getWarpNames()));
        assertTrue(this.service.addWarp("FFA", spawn));
        assertFalse(this.service.addWarp("ffa", null));
        assertTrue(this.service.deleteWarp("SPAWN"));
        assertFalse(this.service.deleteWarp("spawn"));
        assertTrue(this.service.deleteWarp("ffa"));
        assertFalse(this.service.deleteWarp("ffa"));
        assertTrue(this.service.getWarpNames().isEmpty());
    }

    @Test
    void listWarpsCapitalizesLowercaseAndPreservesCaseInsensitiveOrder() {
        this.service.start();
        this.service.addWarp("arena", location(1, 1, 1));
        this.service.addWarp("FFA", location(2, 2, 2));
        this.service.addWarp("Spawn", location(3, 3, 3));
        TestConsoleSender sender = new TestConsoleSender();

        this.service.listWarps(sender);

        assertEquals(Collections.singletonList("LIST Arena, Ffa, Spawn"), sender.getMessages());
        sender.clearMessages();
        this.service.deleteWarp("ffa");
        this.service.deleteWarp("arena");
        this.service.deleteWarp("spawn");
        this.service.listWarps(sender);
        assertEquals(Collections.singletonList("LIST "), sender.getMessages());
    }

    @Test
    void getWarpNamesIsLiveSortedKeySet() {
        this.service.start();
        this.service.addWarp("spawn", null);
        this.service.addWarp("Arena", null);
        List<String> names = new ArrayList<>(this.service.getWarpNames());
        assertEquals(Arrays.asList("Arena", "spawn"), names);
    }
}
