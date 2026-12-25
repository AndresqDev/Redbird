package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapWorlds;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public final class FakeKitmapWorlds implements KitmapWorlds {

    public final List<World> worlds = new ArrayList<>();

    @Override
    public List<World> worlds() {
        return this.worlds;
    }
}
