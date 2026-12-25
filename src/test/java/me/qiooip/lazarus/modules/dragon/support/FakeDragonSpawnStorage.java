package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonSpawnStorage;
import org.bukkit.Location;

public final class FakeDragonSpawnStorage implements DragonSpawnStorage {

    public Location loaded;
    public Location saved;
    public int loadCalls;
    public int saveCalls;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public Location load() {
        this.loadCalls++;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return this.loaded;
    }

    @Override
    public void save(Location location) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saveCalls++;
        this.saved = location;
    }
}
