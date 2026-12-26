package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface PvpProtClaims {

    boolean isSafezoneAt(Player player);

    boolean cancelsPvpTimerEntrance(Location location, Player player);

    PvpProtClaim claimAt(Location location);
}
