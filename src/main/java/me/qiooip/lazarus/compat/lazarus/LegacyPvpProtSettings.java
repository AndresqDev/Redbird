package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.List;

public final class LegacyPvpProtSettings implements PvpProtSettings {

    @Override
    public boolean disableEndEntry() {
        return Config.PVP_PROTECTION_DISABLE_END_ENTRY;
    }

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean kitmapPvpTimerEnabled() {
        return Config.KITMAP_PVP_TIMER_ENABLED;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return Config.WORLD_SPAWNS.get(environment);
    }

    @Override
    public List<ItemStack> disabledItems() {
        return Collections.emptyList();
    }

    @Override
    public List<ItemStack> pickupDenyItems() {
        return Collections.emptyList();
    }
}
