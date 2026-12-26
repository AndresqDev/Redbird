package me.qiooip.lazarus.modules.staffcommands.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface StaffPlayerTimer {

    boolean isPvpProt();

    boolean isActive(Player player);

    void cancel(Player player);

    void activate(Player player, int duration);

    void activatePvpProt(Player player, int duration, Location location);
}
