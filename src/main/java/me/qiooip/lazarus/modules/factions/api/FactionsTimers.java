package me.qiooip.lazarus.modules.factions.api;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.entity.Player;

import java.util.UUID;

public interface FactionsTimers {

    boolean isCreateCooldownActive(Player player);

    long createCooldownRemaining(Player player);

    void activateCreateCooldown(Player player);

    String formatDurationWords(long millis);

    void addDtrRegen(PlayerFaction faction, double dtr);

    void removeDtrRegen(PlayerFaction faction);

    void cancelFactionFreeze(UUID factionId);

    void activateRally(PlayerFaction faction);

    void cancelRally(UUID factionId);

    boolean isHomeTeleportActive(UUID uuid);

    void cancelHomeTeleport(UUID uuid);
}
