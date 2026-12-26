package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.lunarclient.api.LunarPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public final class LegacyLunarPlayers implements LunarPlayers {

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }
}
