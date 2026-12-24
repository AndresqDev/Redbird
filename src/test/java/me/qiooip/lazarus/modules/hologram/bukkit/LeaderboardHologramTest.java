package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.domain.LeaderboardEntry;
import me.qiooip.lazarus.modules.hologram.domain.LeaderboardKind;
import me.qiooip.lazarus.modules.hologram.support.FakeHologramLeaderboards;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LeaderboardHologramTest {

    private World world;
    private FakeHologramLeaderboards leaderboards;

    @BeforeEach
    void setUp() {
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        this.leaderboards = new FakeHologramLeaderboards()
            .put(LeaderboardKind.PLAYER_KILLS,
                Arrays.asList("H1", "H2"),
                "#<number> <player>: <value>",
                Arrays.asList("F1", "F2"),
                new LeaderboardEntry("Alice", 10),
                new LeaderboardEntry("Bob", 5))
            .parameter("playerKills", LeaderboardKind.PLAYER_KILLS);
        this.leaderboards.emptyLineFormat = "<empty><number>";
    }

    private LeaderboardHologram newHologram() {
        return new LeaderboardHologram(5, new Location(this.world, 1.5D, 70.0D, 2.5D),
            LeaderboardKind.PLAYER_KILLS, this.leaderboards);
    }

    private List<String> messages(Hologram hologram) {
        List<String> messages = new ArrayList<>();
        for(HologramEntry entry : hologram.getEntries()) {
            messages.add(entry.getMessage());
        }
        return messages;
    }

    @Test
    void createsHeaderEntriesEmptySlotsAndFooterWithSequentialLocations() {
        LeaderboardHologram hologram = this.newHologram();

        assertEquals(5, hologram.getId());
        assertEquals(LeaderboardKind.PLAYER_KILLS, hologram.getLeaderboardType());
        assertFalse(hologram.getUpdate().get());
        assertEquals(14, hologram.getEntries().size());
        assertEquals(Arrays.asList("H1", "H2", "#1 Alice: 10", "#2 Bob: 5",
            "<empty>3", "<empty>4", "<empty>5", "<empty>6", "<empty>7", "<empty>8",
            "<empty>9", "<empty>10", "F1", "F2"), this.messages(hologram));
        for(int index = 0; index < hologram.getEntries().size(); index++) {
            assertEquals(70.0D - 0.25D * (index + 1), hologram.getEntry(index).getLocation().getY(), 1e-9D);
        }
    }

    @Test
    void createsTenEmptySlotsWhenLeaderboardHasNoEntries() {
        this.leaderboards.put(LeaderboardKind.PLAYER_BALANCE,
            Collections.singletonList("Header"),
            "line",
            Collections.singletonList("Footer"));
        LeaderboardHologram hologram = new LeaderboardHologram(2,
            new Location(this.world, 0.0D, 50.0D, 0.0D), LeaderboardKind.PLAYER_BALANCE, this.leaderboards);

        assertEquals(12, hologram.getEntries().size());
        assertEquals(Arrays.asList("Header", "<empty>1", "<empty>2", "<empty>3", "<empty>4",
            "<empty>5", "<empty>6", "<empty>7", "<empty>8", "<empty>9", "<empty>10", "Footer"),
            this.messages(hologram));
        assertEquals(49.75D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(47.0D, hologram.getEntry(11).getLocation().getY(), 1e-9D);
    }

    @Test
    void tenEntriesDisableEmptySlotsAndMoreThanTenAreStillAccepted() {
        List<LeaderboardEntry> ten = new ArrayList<>();
        for(int index = 1; index <= 10; index++) {
            ten.add(new LeaderboardEntry("P" + index, index));
        }
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS, ten.toArray(new LeaderboardEntry[0]));
        LeaderboardHologram full = this.newHologram();

        assertEquals(14, full.getEntries().size());
        assertEquals("#10 P10: 10", full.getEntry(11).getMessage());
        assertEquals("F1", full.getEntry(12).getMessage());
        assertEquals("F2", full.getEntry(13).getMessage());

        List<LeaderboardEntry> eleven = new ArrayList<>(ten);
        eleven.add(new LeaderboardEntry("P11", 11));
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS, eleven.toArray(new LeaderboardEntry[0]));
        LeaderboardHologram larger = this.newHologram();

        assertEquals(15, larger.getEntries().size());
        assertEquals("#11 P11: 11", larger.getEntry(12).getMessage());
        assertEquals("F1", larger.getEntry(13).getMessage());
        assertEquals("F2", larger.getEntry(14).getMessage());
    }

    @Test
    void updateHologramLinesOverwritesFromFirstBodyIndexAndSetsFlag() {
        LeaderboardHologram hologram = this.newHologram();
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS,
            new LeaderboardEntry("Carol", 99), new LeaderboardEntry("Dave", 42));

        hologram.updateHologramLines(this.leaderboards);

        assertTrue(hologram.getUpdate().get());
        assertEquals(Arrays.asList("H1", "H2", "#1 Carol: 99", "#2 Dave: 42",
            "<empty>3", "<empty>4", "<empty>5", "<empty>6", "<empty>7", "<empty>8",
            "<empty>9", "<empty>10", "F1", "F2"), this.messages(hologram));

        hologram.getUpdate().set(false);
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS);
        hologram.updateHologramLines(this.leaderboards);

        assertTrue(hologram.getUpdate().get());
        assertEquals(14, hologram.getEntries().size());
        assertEquals("#1 Carol: 99", hologram.getEntry(2).getMessage());
    }

    @Test
    void recreateRebuildsLayoutWhenLeaderboardChanges() {
        LeaderboardHologram hologram = this.newHologram();
        this.leaderboards.setEntries(LeaderboardKind.PLAYER_KILLS, new LeaderboardEntry("Solo", 7));

        hologram.createHologramLines(this.leaderboards);

        assertEquals(14, hologram.getEntries().size());
        assertEquals("#1 Solo: 7", hologram.getEntry(2).getMessage());
        assertEquals("<empty>2", hologram.getEntry(3).getMessage());
        assertEquals("<empty>10", hologram.getEntry(11).getMessage());
        assertEquals("F1", hologram.getEntry(12).getMessage());
        assertEquals("F2", hologram.getEntry(13).getMessage());
        assertEquals(69.75D, hologram.getEntry(0).getLocation().getY(), 1e-9D);
        assertEquals(66.5D, hologram.getEntry(13).getLocation().getY(), 1e-9D);
    }

    @Test
    void noArgConstructorStartsWithFalseUpdateFlagAndNullType() {
        LeaderboardHologram hologram = new LeaderboardHologram();

        assertFalse(hologram.getUpdate().get());
        assertEquals(0, hologram.getId());
        assertEquals(0, hologram.getEntries().size());
        assertEquals(0, hologram.getViewers().size());
        assertTrue(hologram.getUpdate().compareAndSet(false, true));
    }
}
