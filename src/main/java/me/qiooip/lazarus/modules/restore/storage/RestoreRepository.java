package me.qiooip.lazarus.modules.restore.storage;

import me.qiooip.lazarus.modules.restore.api.InventoryData;

import java.util.Map;
import java.util.UUID;

public interface RestoreRepository {

    Map<UUID, InventoryData> load(int fileCacheHours);

    void save(Map<UUID, InventoryData> inventories);

    void delete(UUID uuid);
}
