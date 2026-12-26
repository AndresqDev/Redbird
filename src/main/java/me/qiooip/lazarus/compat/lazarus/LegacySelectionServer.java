package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.SelectionServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class LegacySelectionServer implements SelectionServer {

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }
}
