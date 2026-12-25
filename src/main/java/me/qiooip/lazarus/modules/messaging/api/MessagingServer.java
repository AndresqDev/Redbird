package me.qiooip.lazarus.modules.messaging.api;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface MessagingServer {

    Player getPlayer(String name);

    Player getPlayer(UUID uuid);
}
