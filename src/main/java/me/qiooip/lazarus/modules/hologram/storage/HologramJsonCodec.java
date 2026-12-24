package me.qiooip.lazarus.modules.hologram.storage;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;

import java.util.List;

public interface HologramJsonCodec {

    String serialize(List<Hologram> holograms);

    List<Hologram> deserialize(String content);
}
