package me.qiooip.lazarus.modules.freeze.api;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public interface FreezeServer {

    List<Player> getOnlinePlayers();

    Player getPlayer(UUID uuid);

    Player getPlayer(String name);

    CommandSender getConsoleSender();
}
