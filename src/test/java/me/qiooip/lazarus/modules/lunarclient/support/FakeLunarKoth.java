package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarKoth;
import org.bukkit.Location;

public final class FakeLunarKoth implements LunarKoth {

    public String name;
    public Location center;
    public int nameCalls;
    public int centerCalls;

    public FakeLunarKoth(String name, Location center) {
        this.name = name;
        this.center = center;
    }

    @Override
    public String getName() {
        this.nameCalls++;
        return this.name;
    }

    @Override
    public Location getCenter() {
        this.centerCalls++;
        return this.center;
    }
}
