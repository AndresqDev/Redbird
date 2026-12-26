package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface FactionsServer {

    Player getPlayer(UUID uuid);

    OfflinePlayer getOfflinePlayer(String name);

    CommandSender consoleSender();
}
