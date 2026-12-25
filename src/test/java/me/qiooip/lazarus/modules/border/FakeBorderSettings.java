package me.qiooip.lazarus.modules.border.support;

import me.qiooip.lazarus.modules.border.api.BorderSettings;
import org.bukkit.World;

import java.util.EnumMap;
import java.util.Map;

public final class FakeBorderSettings implements BorderSettings {

    public final Map<World.Environment, Integer> sizes = new EnumMap<>(World.Environment.class);

    public FakeBorderSettings() {
        this.sizes.put(World.Environment.NORMAL, 100);
        this.sizes.put(World.Environment.NETHER, 50);
        this.sizes.put(World.Environment.THE_END, 30);
    }

    @Override
    public int borderSize(World.Environment environment) {
        return this.sizes.get(environment);
    }
}
