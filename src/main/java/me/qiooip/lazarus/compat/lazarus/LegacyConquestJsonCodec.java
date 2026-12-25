package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.modules.conquest.storage.ConquestJsonCodec;

public final class LegacyConquestJsonCodec implements ConquestJsonCodec {

    @Override
    public String serialize(ConquestData conquest) {
        return Lazarus.getInstance().getGson().toJson(conquest, ConquestData.class);
    }

    @Override
    public ConquestData deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, ConquestData.class);
    }
}
