package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

public interface LunarFaction {

    List<Player> getOnlinePlayers();

    Location getHome();

    Location getRallyLocation();

    Location getFocusedHome();
}
