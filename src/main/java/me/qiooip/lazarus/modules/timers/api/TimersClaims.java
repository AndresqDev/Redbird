package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface TimersClaims {

    boolean isSafezone(Player player);

    boolean isSafezone(Location location);
}
