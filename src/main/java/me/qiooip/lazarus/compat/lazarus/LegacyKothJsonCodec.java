package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.koth.storage.KothJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.List;

public final class LegacyKothJsonCodec implements KothJsonCodec {

    @Override
    public String serialize(List<KothData> koths) {
        return Lazarus.getInstance().getGson().toJson(koths, GsonUtils.KOTH_TYPE);
    }

    @Override
    public List<KothData> deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, GsonUtils.KOTH_TYPE);
    }
}
