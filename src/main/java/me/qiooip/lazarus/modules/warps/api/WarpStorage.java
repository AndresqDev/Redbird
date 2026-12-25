package me.qiooip.lazarus.modules.warps.api;

import org.bukkit.Location;

import java.util.List;
import java.util.Map;

public interface WarpStorage {

    List<WarpEntry> load();

    void save(Map<String, Location> warps);
}
