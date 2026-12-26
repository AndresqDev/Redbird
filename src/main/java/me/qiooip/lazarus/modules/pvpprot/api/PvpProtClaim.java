package me.qiooip.lazarus.modules.pvpprot.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

public interface PvpProtClaim {

    PvpProtOwner owner();

    List<Player> players();

    Location safeLocation();
}
