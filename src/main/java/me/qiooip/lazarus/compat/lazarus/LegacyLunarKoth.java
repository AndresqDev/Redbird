package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.modules.lunarclient.api.LunarKoth;
import org.bukkit.Location;

import java.util.Objects;

public final class LegacyLunarKoth implements LunarKoth {

    private final KothData data;

    public LegacyLunarKoth(KothData data) {
        this.data = Objects.requireNonNull(data, "data");
    }

    @Override
    public String getName() {
        return this.data.getName();
    }

    @Override
    public Location getCenter() {
        return this.data.getCuboid().getCenterWithMinY();
    }
}
