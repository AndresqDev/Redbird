package me.qiooip.lazarus.modules.restore.storage;

import me.qiooip.lazarus.modules.restore.api.InventoryData;

public interface RestoreJsonCodec {

    String serialize(InventoryData data);

    InventoryData deserialize(String content);
}
