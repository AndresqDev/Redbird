package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.king.api.KingPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyKingPlayers implements KingPlayers {

    @Override
    public Player findOnline(String name) {
        return Bukkit.getPlayer(name);
    }
}
