package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.storage.RestoreRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeRestoreRepository implements RestoreRepository {

    public final Map<UUID, InventoryData> loaded = new HashMap<>();
    public final List<Map<UUID, InventoryData>> saved = new ArrayList<>();
    public final List<UUID> deleted = new ArrayList<>();
    public int loadCalls;
    public int lastFileCacheHours;
    public RuntimeException loadFailure;
    public RuntimeException saveFailure;

    @Override
    public Map<UUID, InventoryData> load(int fileCacheHours) {
        this.loadCalls++;
        this.lastFileCacheHours = fileCacheHours;
        if(this.loadFailure != null) {
            throw this.loadFailure;
        }
        return new HashMap<>(this.loaded);
    }

    @Override
    public void save(Map<UUID, InventoryData> inventories) {
        if(this.saveFailure != null) {
            throw this.saveFailure;
        }
        this.saved.add(new HashMap<>(inventories));
    }

    @Override
    public void delete(UUID uuid) {
        this.deleted.add(uuid);
    }
}
