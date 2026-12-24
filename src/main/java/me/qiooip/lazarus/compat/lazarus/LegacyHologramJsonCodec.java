package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;
import me.qiooip.lazarus.modules.hologram.storage.HologramJsonCodec;
import me.qiooip.lazarus.utils.GsonUtils;

import java.util.List;

public final class LegacyHologramJsonCodec implements HologramJsonCodec {

    @Override
    public String serialize(List<Hologram> holograms) {
        return Lazarus.getInstance().getGson().toJson(holograms, GsonUtils.HOLOGRAMS_TYPE);
    }

    @Override
    public List<Hologram> deserialize(String content) {
        return Lazarus.getInstance().getGson().fromJson(content, GsonUtils.HOLOGRAMS_TYPE);
    }
}
