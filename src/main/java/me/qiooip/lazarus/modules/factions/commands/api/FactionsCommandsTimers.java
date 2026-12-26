package me.qiooip.lazarus.modules.factions.commands.api;

import me.qiooip.lazarus.factions.type.PlayerFaction;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public interface FactionsCommandsTimers {

    boolean isPvpProtectionActive(Player player);

    boolean isCombatTagActive(Player player);

    boolean isHomeTimerActive(Player player);

    void activateHomeTimer(Player player, int delaySeconds, Location location);

    boolean isStuckTimerActive(Player player);

    void activateStuckTimer(Player player, Location location);

    void cancelFactionFreeze(PlayerFaction faction);

    void activateFactionFreeze(PlayerFaction faction, int durationSeconds);

    void addDtrRegen(PlayerFaction faction, double dtr);
}
