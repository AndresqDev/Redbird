package me.qiooip.lazarus.modules.hologram.api;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface HologramPlayers {

    Collection<? extends Player> onlinePlayers();

    Player getPlayer(UUID uuid);
}
