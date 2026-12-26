package me.qiooip.lazarus.modules.basecommands.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.List;

public interface BaseCommandsServer {

    Player player(String name);

    OfflinePlayer offlinePlayer(String name);

    List<Player> onlinePlayers();

    List<World> worlds();

    World world(String name);
}
