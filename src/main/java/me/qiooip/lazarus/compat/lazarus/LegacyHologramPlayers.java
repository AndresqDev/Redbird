package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public final class LegacyHologramPlayers implements HologramPlayers {

    @Override
    public Collection<? extends Player> onlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }

    @Override
    public Player getPlayer(UUID uuid) {
        return Bukkit.getPlayer(uuid);
    }
}
