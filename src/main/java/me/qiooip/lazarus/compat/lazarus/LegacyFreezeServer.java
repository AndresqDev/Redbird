package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.freeze.api.FreezeServer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class LegacyFreezeServer implements FreezeServer {

    @Override
    public List<Player> getOnlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }

    @Override
    public CommandSender getConsoleSender() {
        return Bukkit.getConsoleSender();
    }
}
