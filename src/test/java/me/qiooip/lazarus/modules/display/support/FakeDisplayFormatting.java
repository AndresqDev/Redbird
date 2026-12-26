package me.qiooip.lazarus.modules.display.support;

import me.qiooip.lazarus.modules.display.api.DisplayFormatting;
import org.bukkit.ChatColor;
import org.bukkit.Location;

public final class FakeDisplayFormatting implements DisplayFormatting {

    public String worldName = "world";

    @Override
    public String translate(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }

    @Override
    public String formatMillis(long millis) {
        return "time:" + millis;
    }

    @Override
    public String getLocationName(Location location) {
        return location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ();
    }

    @Override
    public String getLocationNameWithoutY(Location location) {
        return location.getBlockX() + ", " + location.getBlockZ();
    }

    @Override
    public String getWorldName(Location location) {
        return this.worldName;
    }
}
