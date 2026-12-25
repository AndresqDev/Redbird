package me.qiooip.lazarus.modules.koth.api;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import org.bukkit.entity.Player;

public interface KothSelection {

    boolean hasSelection(Player player, KothSelectionArea area);

    void toggleSelection(Player player, KothSelectionArea area);

    boolean hasBothPositions(Player player);

    boolean overlapsClaims(Player player);

    boolean addClaim(Player player, KothData koth);

    Cuboid selectionCuboid(Player player);

    void removeSelectionProcess(Player player);
}
