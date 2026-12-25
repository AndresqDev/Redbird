package me.qiooip.lazarus.modules.conquest.support;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelection;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeConquestSelection implements ConquestSelection {

    public ConquestSelectionArea existingArea;
    public boolean bothPositions;
    public boolean overlap;
    public boolean addClaimResult = true;
    public Cuboid cuboid;
    public final List<ConquestSelectionArea> toggledAreas = new ArrayList<>();
    public final List<Player> toggledPlayers = new ArrayList<>();
    public final List<Player> removedPlayers = new ArrayList<>();
    public final List<Player> claimPlayers = new ArrayList<>();
    public final List<Player> cuboidPlayers = new ArrayList<>();

    @Override
    public boolean hasSelection(Player player, ConquestSelectionArea area) {
        return this.existingArea == area;
    }

    @Override
    public void toggleSelection(Player player, ConquestSelectionArea area) {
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
    public boolean addConquestClaim(Player player) {
        this.claimPlayers.add(player);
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
