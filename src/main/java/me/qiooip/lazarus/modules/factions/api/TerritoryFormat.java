package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.Location;
import org.bukkit.Material;

public interface TerritoryFormat {

    String locationNameWithoutY(Location location);

    String materialName(Material material);
}
