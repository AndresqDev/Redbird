package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.messaging.api.MessagingServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacyMessagingServer implements MessagingServer {

    @Override
    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }
}
