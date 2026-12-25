package me.qiooip.lazarus.modules.kitmap.api;

import org.bukkit.Location;

import java.util.List;

public interface KitmapSettings {

    boolean kitmapModeEnabled();

    boolean clearItemsEnabled();

    int clearItemsInterval();

    boolean disableItemDropInSafezone();

    boolean killRewardEnabled();

    List<String> killRewardCommands();

    Location normalSpawn();
}
