package me.qiooip.lazarus.modules.koth.support;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.api.KothSelection;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeKothSelection implements KothSelection {

    public KothSelectionArea existingArea;
    public boolean bothPositions;
    public boolean overlap;
    public boolean addClaimResult = true;
    public Cuboid cuboid;
    public final List<KothSelectionArea> toggledAreas = new ArrayList<>();
    public final List<Player> toggledPlayers = new ArrayList<>();
    public final List<Player> removedPlayers = new ArrayList<>();
    public final List<Player> claimPlayers = new ArrayList<>();
    public final List<KothData> claimKoths = new ArrayList<>();
    public final List<Player> cuboidPlayers = new ArrayList<>();

    @Override
    public boolean hasSelection(Player player, KothSelectionArea area) {
        return this.existingArea == area;
    }

    @Override
    public void toggleSelection(Player player, KothSelectionArea area) {
        this.toggledPlayers.add(player);
        this.toggledAreas.add(area);
    }

    @Override
    public boolean hasBothPositions(Player player) {
        return this.bothPositions;
    }

    @Override
    public boolean overlapsClaims(Player player) {
        return this.overlap;
    }

    @Override
    public boolean addClaim(Player player, KothData koth) {
        this.claimPlayers.add(player);
        this.claimKoths.add(koth);
        return this.addClaimResult;
    }

    @Override
    public Cuboid selectionCuboid(Player player) {
        this.cuboidPlayers.add(player);
        return this.cuboid;
    }

    @Override
    public void removeSelectionProcess(Player player) {
        this.removedPlayers.add(player);
    }
}
