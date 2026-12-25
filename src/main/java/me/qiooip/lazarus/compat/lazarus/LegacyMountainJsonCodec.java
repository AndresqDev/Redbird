package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.modules.mountain.storage.MountainJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.List;

public final class LegacyMountainJsonCodec implements MountainJsonCodec {

    @Override
    public String serialize(List<MountainData> mountains) {
        return Lazarus.getInstance().getGson().toJson(mountains, GsonUtils.MOUNTAIN_TYPE);
    }

    @Override
    public List<MountainData> deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, GsonUtils.MOUNTAIN_TYPE);
    }
}
