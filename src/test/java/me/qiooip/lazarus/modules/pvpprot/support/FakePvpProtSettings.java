package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtSettings;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakePvpProtSettings implements PvpProtSettings {

    public boolean disableEndEntry;
    public boolean kitmapModeEnabled;
    public boolean kitmapPvpTimerEnabled;
    public final Map<Environment, Location> spawns = new EnumMap<>(Environment.class);
    public final List<ItemStack> disabledItems = new ArrayList<>();
    public final List<ItemStack> pickupDenyItems = new ArrayList<>();
    public int disableEndEntryCalls;
    public int kitmapModeCalls;
    public int kitmapTimerCalls;

    @Override
    public boolean disableEndEntry() {
        this.disableEndEntryCalls++;
        return this.disableEndEntry;
    }

    @Override
    public boolean kitmapModeEnabled() {
        this.kitmapModeCalls++;
        return this.kitmapModeEnabled;
    }

    @Override
    public boolean kitmapPvpTimerEnabled() {
        this.kitmapTimerCalls++;
        return this.kitmapPvpTimerEnabled;
    }

    @Override
    public Location worldSpawn(Environment environment) {
        return this.spawns.get(environment);
    }

    @Override
    public List<ItemStack> disabledItems() {
        return this.disabledItems;
    }

    @Override
    public List<ItemStack> pickupDenyItems() {
        return this.pickupDenyItems;
    }
}
