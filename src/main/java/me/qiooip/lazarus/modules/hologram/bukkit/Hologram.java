package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.api.HologramLeaderboards;
import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public abstract class Hologram {

    protected int id;
    protected Location location;

    protected transient Set<UUID> viewers;
    protected transient List<HologramEntry> entries;

    public Hologram() {
        this.viewers = new HashSet<>();
        this.entries = new ArrayList<>();
    }

    public Hologram(int id, Location location) {
        this();
        this.id = id;
        this.location = location;
    }

    public int getId() {
        return this.id;
    }

    public Location getLocation() {
        return this.location;
    }

    public Set<UUID> getViewers() {
        return this.viewers;
    }

    public List<HologramEntry> getEntries() {
        return this.entries;
    }

    public void decrementId() {
        this.id--;
    }

    public void addEntry(String message, Location location) {
        int entityId = this.getEntityId();
        this.entries.add(new HologramEntry(entityId, message, location));
    }

    public void addEntry(int index, String message, Location location) {
        int entityId = this.getEntityId();
        this.entries.add(index, new HologramEntry(entityId, message, location));
    }

    public HologramEntry getEntry(int index) {
        return this.entries.get(index);
    }

    public void removeEntry(int index) {
        this.entries.remove(index);
    }

    public void updateMessage(int index, String message) {
        this.entries.get(index).setMessage(message);
    }

    public int getEntityId() {
        return ThreadLocalRandom.current().nextInt(100_000_000, 200_000_000);
    }

    public Location getLineLocation(Location parent) {
        return parent.clone().subtract(0, 0.25, 0);
    }

    public void sendHologram(Player player, HologramPackets packets) {
        for(HologramEntry entry : this.entries) {
            if(entry.getMessage().isEmpty()) continue;

            packets.spawn(player, entry.getEntityId(), entry.getLocation(), entry.getMessage());
        }
    }

    public void removeHologram(Player player, HologramPackets packets) {
        this.entries.forEach(entry -> packets.destroy(player, entry.getEntityId()));
    }

    public void teleportHologram(Player player, HologramPackets packets) {
        Location lineLocation = player.getEyeLocation().clone();
        this.location = lineLocation;

        for(HologramEntry entry : this.entries) {
            lineLocation = this.getLineLocation(lineLocation);
            entry.setLocation(lineLocation);

            if(!entry.getMessage().isEmpty()) {
                packets.teleport(player, entry.getEntityId(), lineLocation);
            }
        }
    }

    public void refreshForViewers(HologramPackets packets, HologramPlayers players) {
        this.forEachViewer(viewer -> {
            this.removeHologram(viewer, packets);
            this.sendHologram(viewer, packets);
        }, players);
    }

    public void refreshForViewersAsync(HologramScheduler scheduler, HologramPackets packets, HologramPlayers players) {
        scheduler.runAsync(() -> this.refreshForViewers(packets, players));
    }

    public void forEachViewer(Consumer<Player> action, HologramPlayers players) {
        for(UUID viewer : this.viewers) {
            Player player = players.getPlayer(viewer);

            if(player != null) {
                action.accept(player);
            }
        }
    }

    public void forEachViewerAsync(Consumer<Player> action, HologramScheduler scheduler, HologramPlayers players) {
        scheduler.runAsync(() -> this.forEachViewer(action, players));
    }

    public boolean isInSameWorld(Player player) {
        return player.getWorld().getName().equals(this.location.getWorld().getName());
    }

    public abstract void createHologramLines(HologramLeaderboards leaderboards);
}
