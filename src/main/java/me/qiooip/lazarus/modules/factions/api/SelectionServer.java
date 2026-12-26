package me.qiooip.lazarus.modules.factions.api;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface SelectionServer {

    Player getPlayer(UUID uuid);
}
