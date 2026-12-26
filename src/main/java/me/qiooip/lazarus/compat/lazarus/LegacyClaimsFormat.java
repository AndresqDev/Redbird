package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Location;
import org.bukkit.Material;

public final class LegacyClaimsFormat implements TerritoryFormat {

    @Override
    public String locationNameWithoutY(Location location) {
        return StringUtils.getLocationNameWithoutY(location);
    }

    @Override
    public String materialName(Material material) {
        return ItemUtils.getMaterialName(material);
    }
}
