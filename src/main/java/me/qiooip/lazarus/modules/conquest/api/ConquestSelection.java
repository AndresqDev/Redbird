package me.qiooip.lazarus.modules.conquest.api;

import me.qiooip.lazarus.games.Cuboid;
import org.bukkit.entity.Player;

public interface ConquestSelection {

    boolean hasSelection(Player player, ConquestSelectionArea area);

    void toggleSelection(Player player, ConquestSelectionArea area);

    boolean hasBothPositions(Player player);

    boolean overlapsClaims(Player player);

    boolean addConquestClaim(Player player);

    Cuboid selectionCuboid(Player player);

    void removeSelectionProcess(Player player);
}
