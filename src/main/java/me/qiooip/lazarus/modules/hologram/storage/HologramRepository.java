package me.qiooip.lazarus.modules.hologram.storage;

import me.qiooip.lazarus.modules.hologram.bukkit.Hologram;

import java.util.List;

public interface HologramRepository {

    List<Hologram> load();

    void save(List<Hologram> holograms);
}
