package me.qiooip.lazarus.modules.pvp.api;

import org.bukkit.entity.Player;

import java.util.UUID;

public interface PvpEventConsumer {

    void onFactionDisband(UUID factionId, boolean playerFaction);

    void onPlayerJoinFaction(Player player, PvpFaction faction);

    void onPlayerLeaveFaction(Player player, PvpFaction faction, boolean disbandReason);
}
