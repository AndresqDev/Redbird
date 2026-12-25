package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonFormatter;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;

public final class FakeDragonFormatter implements DragonFormatter {

    public final List<Location> spawnLocations = new ArrayList<>();
    public final List<String> spawnMessages = new ArrayList<>();

    @Override
    public boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch(NumberFormatException error) {
            return false;
        }
    }

    @Override
    public String formatLocation(Location location) {
        return "LOC:" + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
    }

    @Override
    public String formatLocationWithWorld(Location location) {
        return "LOCW:" + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ();
    }

    @Override
    public String formatSpawnPlaceholders(Location spawnLocation, String message) {
        this.spawnLocations.add(spawnLocation);
        this.spawnMessages.add(message);
        return "F:" + message;
    }
}
