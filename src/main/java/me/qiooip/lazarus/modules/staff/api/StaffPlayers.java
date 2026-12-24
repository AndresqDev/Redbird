package me.qiooip.lazarus.modules.staff.api;

import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface StaffPlayers {

    Collection<? extends Player> onlinePlayers();

    Player getPlayer(String name);

    Player getPlayer(UUID uuid);

    int maxPlayers();
}
