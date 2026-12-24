package me.qiooip.lazarus.modules.hologram.bukkit;

import me.qiooip.lazarus.modules.hologram.api.Cancellable;
import me.qiooip.lazarus.modules.hologram.api.HologramPackets;
import me.qiooip.lazarus.modules.hologram.api.HologramPlayers;
import me.qiooip.lazarus.modules.hologram.api.HologramScheduler;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class HologramRenderTask implements Runnable {

    private static final int DISTANCE = 48 * 48;

    private final HologramService service;
    private final HologramPackets packets;
    private final HologramPlayers players;
    private final Cancellable handle;

    public HologramRenderTask(HologramService service, HologramPackets packets, HologramPlayers players,
                              HologramScheduler scheduler) {
        this.service = service;
        this.packets = packets;
        this.players = players;
        this.handle = scheduler.scheduleAsyncTimer(this, 0L, 40L);
    }

    public void cancel() {
        this.handle.cancel();
    }

    public void renderOrRemoveHolograms(Player player) {
        for(Hologram hologram : this.service.getHolograms()) {
            this.renderOrRemoveHologram(player, hologram);
        }
    }

    private void renderOrRemoveHologram(Player player, Hologram hologram) {
        if(!hologram.isInSameWorld(player)) return;

        UUID playerUuid = player.getUniqueId();
        Set<UUID> viewers = hologram.getViewers();
        int distance = this.getHologramDistance(player, hologram);

        if(distance > DISTANCE && viewers.contains(playerUuid)) {
            viewers.remove(playerUuid);
            hologram.removeHologram(player, this.packets);
        } else if(!viewers.contains(playerUuid)) {
            viewers.add(playerUuid);
            hologram.sendHologram(player, this.packets);
        }
    }

    private int getHologramDistance(Player player, Hologram hologram) {
        return (int) Math.round(hologram.getLocation().distanceSquared(player.getLocation()));
    }

    private void updateLeaderboardHologram(LeaderboardHologram hologram) {
        if(!hologram.getUpdate().get()) return;

        hologram.forEachViewer(viewer -> hologram.getEntries().forEach(entry ->
            this.packets.updateMessage(viewer, entry.getEntityId(), entry.getMessage())), this.players);

        hologram.getUpdate().set(false);
    }

    @Override
    public void run() {
        List<Hologram> holograms = this.service.getHolograms();
        if(holograms.isEmpty()) return;

        for(Hologram hologram : holograms) {
            for(Player player : this.players.onlinePlayers()) {
                this.renderOrRemoveHologram(player, hologram);
            }

            if(hologram instanceof LeaderboardHologram) {
                this.updateLeaderboardHologram((LeaderboardHologram) hologram);
            }
        }
    }
}
