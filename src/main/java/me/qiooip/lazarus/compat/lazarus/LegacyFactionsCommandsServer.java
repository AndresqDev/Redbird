package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.commands.api.FactionsCommandsServer;
import me.qiooip.lazarus.utils.Messages;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public final class LegacyFactionsCommandsServer implements FactionsCommandsServer {

    @Override
    public OfflinePlayer offlinePlayer(String name) {
        return Bukkit.getOfflinePlayer(name);
    }

    @Override
    public List<Player> onlinePlayers() {
        return new ArrayList<>(Bukkit.getOnlinePlayers());
    }

    @Override
    public void broadcast(String message) {
        Messages.sendMessage(message);
    }

    @Override
    public void broadcastWithPermission(String message, String permission) {
        Messages.sendMessage(message, permission);
    }

    @Override
    public void sendComponent(Player player, BaseComponent[] component) {
        player.spigot().sendMessage(component);
    }
}
