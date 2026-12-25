package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.restore.api.InventoryData;
import me.qiooip.lazarus.modules.restore.storage.RestoreJsonCodec;

public final class LegacyRestoreJsonCodec implements RestoreJsonCodec {

    @Override
    public String serialize(InventoryData data) {
        return Lazarus.getInstance().getGson().toJson(data, InventoryData.class);
    }

    @Override
    public InventoryData deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, InventoryData.class);
    }
}
