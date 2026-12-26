package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public interface PvpProtSettings {

    boolean disableEndEntry();

    boolean kitmapModeEnabled();

    boolean kitmapPvpTimerEnabled();

    Location worldSpawn(Environment environment);

    List<ItemStack> disabledItems();

    List<ItemStack> pickupDenyItems();
}
