package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LegacyTopCommandsServer implements TopCommandsServer {

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public int maxPlayers() {
        return Bukkit.getMaxPlayers();
    }

    @Override
    public Player player(String name) {
        return Bukkit.getPlayer(name);
    }

    @Override
    public OfflinePlayer offlinePlayer(UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }
}
