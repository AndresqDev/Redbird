package me.qiooip.lazarus.modules.warps.support;

import me.qiooip.lazarus.modules.warps.api.WarpEntry;
import me.qiooip.lazarus.modules.warps.api.WarpStorage;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FakeWarpStorage implements WarpStorage {

    public List<WarpEntry> entries = new ArrayList<>();
    public final Map<String, Location> saved = new LinkedHashMap<>();
    public int loadCalls;
    public int saveCalls;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public List<WarpEntry> load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return this.entries;
    }

    @Override
    public void save(Map<String, Location> warps) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saveCalls++;
        this.saved.clear();
        this.saved.putAll(warps);
    }
}
