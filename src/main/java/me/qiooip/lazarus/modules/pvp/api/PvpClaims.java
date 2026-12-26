package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface PvpClaims {

    boolean isSafezone(Player player);

    boolean isSafezone(Location location);
}
