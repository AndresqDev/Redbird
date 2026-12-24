package me.qiooip.lazarus.modules.hologram.bukkit;

import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StaticHologramTest {

    private World world;

    @BeforeEach
    void setUp() {
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
    }

    private StaticHologram hologram(int id) {
        return new StaticHologram(id, new Location(this.world, 1.5D, 70.62D, 2.5D));
    }

    @Test
    void constructorCreatesEditableDefaultLineAndEntry() {
        StaticHologram hologram = this.hologram(1);

        assertEquals(1, hologram.getId());
        assertEquals(Collections.singletonList("Hologram 1 (edit me)"), hologram.getLines());
        assertEquals(1, hologram.getEntries().size());
        assertEquals("Hologram 1 (edit me)", hologram.getEntry(0).getMessage());
        assertEquals(70.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(hologram.getEntry(0).getLocation(), hologram.getLastLineLocation());
        assertSame(hologram.getEntry(0).getLocation(), hologram.getLineLocationAtIndex(0));
    }

    @Test
    void addLineAppendsAndDependsOnLastEntryLocation() {
        StaticHologram hologram = this.hologram(2);

        hologram.addLine("second");
        hologram.addLine("third");

        assertEquals(Arrays.asList("Hologram 2 (edit me)", "second", "third"), hologram.getLines());
        assertEquals(3, hologram.getEntries().size());
        assertEquals(70.12D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(69.87D, hologram.getEntry(2).getLocation().getY(), 1e-9D);
        assertEquals(69.87D, hologram.getLastLineLocation().getY(), 1e-9D);
    }

    @Test
    void addLineAfterRemovingEveryLineAnchorsToHologramLocation() {
        StaticHologram hologram = this.hologram(3);
        assertTrue(hologram.removeLine(0));
        assertTrue(hologram.getEntries().isEmpty());
        assertTrue(hologram.getLines().isEmpty());
        assertSame(hologram.getLocation(), hologram.getLastLineLocation());
        assertSame(hologram.getLocation(), hologram.getLineLocationAtIndex(5));

        hologram.addLine("fresh");

        assertEquals(Collections.singletonList("fresh"), hologram.getLines());
        assertEquals(1, hologram.getEntries().size());
        assertEquals(70.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
    }

    @Test
    void insertLineRejectsOutOfBoundsAndShiftsLocationsFromIndex() {
        StaticHologram hologram = this.hologram(4);
        hologram.addLine("second");
        hologram.addLine("third");

        assertFalse(hologram.addLine(-1, "bad"));
        assertFalse(hologram.addLine(3, "bad"));
        assertEquals(3, hologram.getEntries().size());

        assertTrue(hologram.addLine(1, "inserted"));

        assertEquals(Arrays.asList("Hologram 4 (edit me)", "inserted", "second", "third"), hologram.getLines());
        assertEquals(Arrays.asList("Hologram 4 (edit me)", "inserted", "second", "third"),
            Arrays.asList(hologram.getEntry(0).getMessage(), hologram.getEntry(1).getMessage(),
                hologram.getEntry(2).getMessage(), hologram.getEntry(3).getMessage()));
        assertEquals(70.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(69.87D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(69.62D, hologram.getEntry(2).getLocation().getY(), 1e-9D);
        assertEquals(69.37D, hologram.getEntry(3).getLocation().getY(), 1e-9D);
    }

    @Test
    void insertAtLastIndexIsAcceptedAndInsertedLineGoesBelowIt() {
        StaticHologram hologram = this.hologram(5);
        hologram.addLine("second");

        assertTrue(hologram.addLine(1, "inserted"));

        assertEquals(Arrays.asList("Hologram 5 (edit me)", "inserted", "second"), hologram.getLines());
        assertEquals(70.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(69.87D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertEquals(69.62D, hologram.getEntry(2).getLocation().getY(), 1e-9D);
        assertEquals("second", hologram.getEntry(2).getMessage());
    }

    @Test
    void insertWithEmptyEntriesRejectsEveryIndex() {
        StaticHologram hologram = this.hologram(6);
        assertTrue(hologram.removeLine(0));

        assertFalse(hologram.addLine(0, "line"));
        assertFalse(hologram.addLine(-1, "line"));
        assertFalse(hologram.addLine(1, "line"));
        assertTrue(hologram.getLines().isEmpty());
        assertTrue(hologram.getEntries().isEmpty());
    }

    @Test
    void updateLineValidatesBoundsAndUpdatesBothStructures() {
        StaticHologram hologram = this.hologram(7);

        assertFalse(hologram.updateLine(-1, "bad"));
        assertFalse(hologram.updateLine(1, "bad"));
        assertEquals("Hologram 7 (edit me)", hologram.getLines().get(0));
        assertEquals("Hologram 7 (edit me)", hologram.getEntry(0).getMessage());

        assertTrue(hologram.updateLine(0, "changed"));

        assertEquals("changed", hologram.getLines().get(0));
        assertEquals("changed", hologram.getEntry(0).getMessage());
    }

    @Test
    void removeLineValidatesBoundsAndRemovesBothLists() {
        StaticHologram hologram = this.hologram(8);
        hologram.addLine("second");

        assertFalse(hologram.removeLine(-1));
        assertFalse(hologram.removeLine(2));
        assertEquals(2, hologram.getLines().size());

        assertTrue(hologram.removeLine(0));

        assertEquals(Collections.singletonList("second"), hologram.getLines());
        assertEquals(1, hologram.getEntries().size());
        assertEquals("second", hologram.getEntry(0).getMessage());
    }

    @Test
    void recreateClearsEntriesAndRebuildsFromLines() {
        StaticHologram hologram = this.hologram(9);
        hologram.getEntries().clear();
        hologram.getLines().add("second");

        hologram.createHologramLines(null);

        assertEquals(2, hologram.getEntries().size());
        assertEquals("Hologram 9 (edit me)", hologram.getEntry(0).getMessage());
        assertEquals("second", hologram.getEntry(1).getMessage());
        assertEquals(70.37D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(70.12D, hologram.getEntry(1).getLocation().getY(), 1e-9D);
        assertTrue(hologram.getEntry(0).getEntityId() >= 100_000_000);
        assertTrue(hologram.getEntry(0).getEntityId() < 200_000_000);
    }

    @Test
    void defaultNoArgStateHasNoLinesUntilGsonPopulatesThem() {
        StaticHologram hologram = new StaticHologram();

        assertNull(hologram.getLines());
        assertEquals(0, hologram.getId());
        assertNull(hologram.getLocation());
    }
}
