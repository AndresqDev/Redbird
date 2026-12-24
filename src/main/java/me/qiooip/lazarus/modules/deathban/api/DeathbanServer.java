package me.qiooip.lazarus.modules.deathban.api;

import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public interface DeathbanServer {

    boolean isDeathbanFaction(Player player);

    void saveInventoryUponDeath(Player player);

    boolean fireDeathbanEvent(Player player);

    void kick(Player player, String message);

    boolean isEotwActive();

    void broadcastStaff(String message);

    String formatLocation(Location location);

    OfflinePlayer findOfflinePlayer(String name);

    void runSyncLater(Runnable runnable, long delayTicks);

    void runAsync(Runnable runnable);

    void logLoaded(int count);

    void logSaved(int count);

    void logDeleted(int count);
}
