package me.qiooip.lazarus.modules.timers.api;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface TimersPlayers {

    Player getPlayer(UUID uuid);
}
