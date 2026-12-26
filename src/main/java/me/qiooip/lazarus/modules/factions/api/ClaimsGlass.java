package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public interface ClaimsGlass {

    void generateSelectionPillar(Player player, Location location, Material material, byte data);

    void clearSelectionVisuals(Player player);

    void clearSelectionVisualsAt(Player player, Location clicked);

    void generateMapPillar(Player player, Location location, Material material, byte data);

    void clearMapVisuals(Player player);
}
