package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.factions.api.GlassPlayers;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collection;

public final class LegacyGlassPlayers implements GlassPlayers {

    @Override
    public Collection<? extends Player> getOnlinePlayers() {
        return Bukkit.getOnlinePlayers();
    }
}
