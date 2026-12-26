package me.qiooip.lazarus.modules.lunarclient.api;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface LunarPlayers {

    Player getPlayer(UUID uuid);

    Collection<? extends Player> onlinePlayers();
}
