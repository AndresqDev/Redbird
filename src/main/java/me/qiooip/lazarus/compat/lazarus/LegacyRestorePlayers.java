package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.restore.api.RestorePlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyRestorePlayers implements RestorePlayers {

    @Override
    public Player findOnline(String name) {
        return Bukkit.getPlayer(name);
    }
}
