package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.loot.storage.LootJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.List;

public final class LegacyLootJsonCodec implements LootJsonCodec {

    @Override
    public String serialize(List<LootData> loots) {
        return Lazarus.getInstance().getGson().toJson(loots, GsonUtils.LOOT_TYPE);
    }

    @Override
    public List<LootData> deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, GsonUtils.LOOT_TYPE);
    }
}
