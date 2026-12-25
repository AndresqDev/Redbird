package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dragon.api.DragonPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public final class LegacyDragonPlayers implements DragonPlayers {

    @Override
    public Player findPlayer(String name) {
        return Bukkit.getPlayer(name);
    }
}
