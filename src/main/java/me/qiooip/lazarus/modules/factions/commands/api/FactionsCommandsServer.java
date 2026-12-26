package me.qiooip.lazarus.modules.factions.commands.api;

import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;

public interface FactionsCommandsServer {

    OfflinePlayer offlinePlayer(String name);

    List<Player> onlinePlayers();

    void broadcast(String message);

    void broadcastWithPermission(String message, String permission);

    void sendComponent(Player player, BaseComponent[] component);
}
