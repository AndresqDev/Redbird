package me.qiooip.lazarus.modules.factions.listeners.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface FactionsListenersTimers {

    boolean isPvpProtectionActive(Player player);

    void pausePvpProtection(Player player, boolean pause, Location location);

    boolean isCombatTagActive(Player player);

    boolean isHomeTimerActive(Player player);

    void cancelHomeTimer(Player player);

    boolean isStuckTimerActive(Player player);

    void cancelStuckTimer(Player player);

    void cancelEnderPearlTimer(Player player);
}
