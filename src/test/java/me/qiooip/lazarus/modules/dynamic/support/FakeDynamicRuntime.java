package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicRuntime;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicRuntime implements DynamicRuntime {

    public boolean spigot18 = true;
    public final List<String> calls = new ArrayList<>();
    public Player lightningPlayer;
    public Location lightningLocation;

    @Override
    public void resetWeatherDurations() {
        this.calls.add("weather");
    }

    @Override
    public void installListeners() {
        this.calls.add("listeners");
    }

    @Override
    public boolean isSpigot18() {
        this.calls.add("spigot18");
        return this.spigot18;
    }

    @Override
    public void strikeLightningEffect(Player player, Location location) {
        this.calls.add("lightning");
        this.lightningPlayer = player;
        this.lightningLocation = location;
    }
}
