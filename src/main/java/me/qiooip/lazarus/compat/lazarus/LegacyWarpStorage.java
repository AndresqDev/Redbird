package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.api.WarpStorage;
import me.qiooip.lazarus.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class LegacyWarpStorage implements WarpStorage {

    @Override
    public List<WarpEntry> load() {
        ConfigurationSection section = Lazarus.getInstance().getUtilitiesFile().getSection("WARPS");
        List<WarpEntry> entries = new ArrayList<>();
        if(section == null) return entries;

        section.getKeys(false).forEach(warp -> entries.add(new WarpEntry(warp,
            LocationUtils.stringToLocation(section.getString(warp)))));
        return entries;
    }

    @Override
    public void save(Map<String, Location> warps) {
        ConfigurationSection section = Lazarus.getInstance().getUtilitiesFile().createSection("WARPS");
        warps.forEach((name, location) -> section.set(name, LocationUtils.locationToString(location)));

        Lazarus.getInstance().getUtilitiesFile().save();
    }
}
