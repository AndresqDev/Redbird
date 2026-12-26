package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.OfflinePlayer;

import java.util.UUID;

public interface ClaimsServer {

    OfflinePlayer getOfflinePlayer(UUID uuid);
}
