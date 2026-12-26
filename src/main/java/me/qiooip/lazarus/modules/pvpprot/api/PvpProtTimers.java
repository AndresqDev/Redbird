package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface PvpProtTimers {

    boolean isActive(Player player);

    void pause(Player player, boolean pause);

    void activate(Player player, Location location);

    void cancel(Player player);

    void cancelEnderPearlTimer(Player player);

    String dynamicTimeLeft(Player player);
}
