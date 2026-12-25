package me.qiooip.lazarus.modules.cobwebremover.bukkit;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverClock;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverScheduler;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverSettings;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverTask;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public final class CobwebRemoverService implements Listener {

    private static final int REMOVAL_LIMIT = 50;

    private final CobwebRemoverSettings settings;
    private final CobwebRemoverClock clock;
    private final CobwebRemoverScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<Location, Long> cobwebs;
    private CobwebRemoverTask removalTask;
    private boolean listenerRegistered;

    public CobwebRemoverService(
        CobwebRemoverSettings settings,
        CobwebRemoverClock clock,
        CobwebRemoverScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.cobwebs = new ConcurrentHashMap<>();
    }

    public void start() {
        if(!this.settings.enabled()) return;

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.removalTask = this.scheduler.runAsyncTimer(this::removeExpiredCobwebs, 0L, 20L);
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }

        this.cobwebs.keySet().forEach(location -> location.getBlock().setType(Material.AIR));
        this.cobwebs.clear();

        if(this.removalTask != null) {
            this.removalTask.cancel();
            this.removalTask = null;
        }
    }

    private void scheduleForRemoval(Location blockLocation) {
        this.cobwebs.put(blockLocation, this.clock.currentTimeMillis()
            + this.settings.removeAfterSeconds() * 1000L);
    }

    private void removeExpiredCobwebs() {
        List<Location> toRemove = new ArrayList<>();
        Iterator<Entry<Location, Long>> iterator = this.cobwebs.entrySet().iterator();

        while(iterator.hasNext() && toRemove.size() < REMOVAL_LIMIT) {
            Entry<Location, Long> entry = iterator.next();
            if(entry.getValue() > this.clock.currentTimeMillis()) continue;

            toRemove.add(entry.getKey());
            iterator.remove();
        }

        this.scheduler.sync(() -> toRemove.forEach(location ->
            location.getBlock().setType(Material.AIR)));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if(!this.settings.enabled() || block.getType() != Material.WEB) return;

        this.scheduleForRemoval(block.getLocation());
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if(!this.settings.enabled() || block.getType() != Material.WEB) return;

        this.cobwebs.remove(block.getLocation());
    }
}
