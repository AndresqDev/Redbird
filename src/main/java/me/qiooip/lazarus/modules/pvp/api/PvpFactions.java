package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface PvpFactions {

    PvpFaction playerFaction(Player player);

    PvpFaction playerFaction(UUID uuid);
}
