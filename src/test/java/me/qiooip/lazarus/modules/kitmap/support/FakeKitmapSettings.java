package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapSettings;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public final class FakeKitmapSettings implements KitmapSettings {

    public boolean kitmapModeEnabled = true;
    public boolean clearItemsEnabled;
    public int clearItemsInterval = 30;
    public boolean disableItemDropInSafezone = true;
    public boolean killRewardEnabled = true;
    public final List<String> killRewardCommands = new ArrayList<>();
    public Location normalSpawn;

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapModeEnabled;
    }

    @Override
    public boolean clearItemsEnabled() {
        return this.clearItemsEnabled;
    }

    @Override
    public int clearItemsInterval() {
        return this.clearItemsInterval;
    }

    @Override
    public boolean disableItemDropInSafezone() {
        return this.disableItemDropInSafezone;
    }

    @Override
    public boolean killRewardEnabled() {
        return this.killRewardEnabled;
    }

    @Override
    public List<String> killRewardCommands() {
        return this.killRewardCommands;
    }

    @Override
    public Location normalSpawn() {
        return this.normalSpawn;
    }
}
