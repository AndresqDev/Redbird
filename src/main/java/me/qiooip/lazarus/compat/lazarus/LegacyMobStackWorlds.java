package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.mobstack.api.MobStackWorlds;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.List;

public final class LegacyMobStackWorlds implements MobStackWorlds {

    @Override
    public List<World> worlds() {
        return Bukkit.getWorlds();
    }
}
