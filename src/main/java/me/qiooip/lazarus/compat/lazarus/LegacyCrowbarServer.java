package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyCrowbarServer implements CrowbarServer {

    @Override
    public Player getPlayer(String name) {
        return Bukkit.getPlayer(name);
    }
}
