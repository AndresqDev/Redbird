package me.qiooip.lazarus.modules.deathban.support;

import me.qiooip.lazarus.modules.deathban.api.DeathbanServer;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeDeathbanServer implements DeathbanServer {

    public boolean factionDeathban = true;
    public final List<Player> inventorySaves = new ArrayList<>();
    public boolean deathbanEventCancelled;
    public int deathbanEventCalls;
    public final List<Kick> kicks = new ArrayList<>();
    public boolean eotwActive;
    public final List<String> broadcasts = new ArrayList<>();
    public final Map<String, OfflinePlayer> offlinePlayers = new HashMap<>();
    public final List<Runnable> syncLaterTasks = new ArrayList<>();
    public final List<Long> syncLaterDelays = new ArrayList<>();
    public final List<Runnable> asyncTasks = new ArrayList<>();
    public final List<Integer> loadedLogs = new ArrayList<>();
    public final List<Integer> savedLogs = new ArrayList<>();
    public final List<Integer> deletedLogs = new ArrayList<>();

    @Override
    public boolean isDeathbanFaction(Player player) {
        return this.factionDeathban;
    }

    @Override
    public void saveInventoryUponDeath(Player player) {
        this.inventorySaves.add(player);
    }

    @Override
    public boolean fireDeathbanEvent(Player player) {
        this.deathbanEventCalls++;
        return this.deathbanEventCancelled;
    }

    @Override
    public void kick(Player player, String message) {
        this.kicks.add(new Kick(player, message));
    }

    @Override
    public boolean isEotwActive() {
        return this.eotwActive;
    }

    @Override
    public void broadcastStaff(String message) {
        this.broadcasts.add(message);
    }

    @Override
    public String formatLocation(Location location) {
        return location.getWorld().getName() + ":" + location.getBlockX() + ","
            + location.getBlockY() + "," + location.getBlockZ();
    }

    @Override
    public OfflinePlayer findOfflinePlayer(String name) {
        return this.offlinePlayers.get(name);
    }

    @Override
    public void runSyncLater(Runnable runnable, long delayTicks) {
        this.syncLaterTasks.add(runnable);
        this.syncLaterDelays.add(delayTicks);
    }

    @Override
    public void runAsync(Runnable runnable) {
        this.asyncTasks.add(runnable);
    }

    @Override
    public void logLoaded(int count) {
        this.loadedLogs.add(count);
    }

    @Override
    public void logSaved(int count) {
        this.savedLogs.add(count);
    }

    @Override
    public void logDeleted(int count) {
        this.deletedLogs.add(count);
    }

    public void runAllAsync() {
        while(!this.asyncTasks.isEmpty()) {
            this.asyncTasks.remove(0).run();
        }
    }

    public void runAllSyncLater() {
        while(!this.syncLaterTasks.isEmpty()) {
            this.syncLaterTasks.remove(0).run();
        }
    }

    public static final class Kick {

        public final Player player;
        public final String message;

        private Kick(Player player, String message) {
            this.player = player;
            this.message = message;
        }
    }
}
