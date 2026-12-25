package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.kitmap.api.KitmapWorlds;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.List;

public final class LegacyKitmapWorlds implements KitmapWorlds {

    @Override
    public List<World> worlds() {
        return Bukkit.getWorlds();
    }
}
