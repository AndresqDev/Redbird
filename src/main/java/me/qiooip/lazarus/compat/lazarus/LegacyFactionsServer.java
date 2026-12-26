package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.FactionsServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyFactionsServer implements FactionsServer {

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public OfflinePlayer getOfflinePlayer(String name) {
        return Bukkit.getOfflinePlayer(name);
    }

    @Override
    public CommandSender consoleSender() {
        return Bukkit.getConsoleSender();
    }
}
