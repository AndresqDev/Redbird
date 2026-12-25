package me.qiooip.lazarus.modules.mobstack.support;

import me.qiooip.lazarus.modules.mobstack.api.MobStackWorlds;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

public final class FakeMobStackWorlds implements MobStackWorlds {

    public final List<World> worlds = new ArrayList<>();

    @Override
    public List<World> worlds() {
        return this.worlds;
    }
}
