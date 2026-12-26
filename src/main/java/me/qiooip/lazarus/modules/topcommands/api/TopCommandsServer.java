package me.qiooip.lazarus.modules.topcommands.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface TopCommandsServer {

    List<Player> onlinePlayers();

    int maxPlayers();

    Player player(String name);

    OfflinePlayer offlinePlayer(UUID uuid);
}
