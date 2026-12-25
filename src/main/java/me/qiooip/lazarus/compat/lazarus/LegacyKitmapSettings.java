package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.kitmap.api.KitmapSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;

import java.util.List;

public final class LegacyKitmapSettings implements KitmapSettings {

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean clearItemsEnabled() {
        return Config.KITMAP_CLEAR_ITEMS_ENABLED;
    }

    @Override
    public int clearItemsInterval() {
        return Config.KITMAP_CLEAR_ITEMS_INTERVAL;
    }

    @Override
    public boolean disableItemDropInSafezone() {
        return Config.KITMAP_DISABLE_ITEM_DROP_IN_SAFEZONE;
    }

    @Override
    public boolean killRewardEnabled() {
        return Config.KITMAP_KILL_REWARD_ENABLED;
    }

    @Override
    public List<String> killRewardCommands() {
        return Config.KITMAP_KILL_REWARD;
    }

    @Override
    public Location normalSpawn() {
        return Config.WORLD_SPAWNS.get(Environment.NORMAL);
    }
}
