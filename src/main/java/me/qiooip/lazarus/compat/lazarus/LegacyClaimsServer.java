package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.ClaimsServer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.UUID;

public final class LegacyClaimsServer implements ClaimsServer {

    @Override
    public OfflinePlayer getOfflinePlayer(UUID uuid) {
        return Bukkit.getOfflinePlayer(uuid);
    }
}
