package me.qiooip.lazarus.modules.kitmap.bukkit;

import me.qiooip.lazarus.modules.kitmap.api.KitmapClaims;
import me.qiooip.lazarus.modules.kitmap.api.KitmapCommands;
import me.qiooip.lazarus.modules.kitmap.api.KitmapMessages;
import me.qiooip.lazarus.modules.kitmap.api.KitmapScheduler;
import me.qiooip.lazarus.modules.kitmap.api.KitmapSettings;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTaskHandle;
import me.qiooip.lazarus.modules.kitmap.api.KitmapTimers;
import me.qiooip.lazarus.modules.kitmap.api.KitmapWorlds;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.List;
import java.util.Objects;

public final class KitmapService implements Listener {

    private final KitmapSettings settings;
    private final KitmapTimers timers;
    private final KitmapClaims claims;
    private final KitmapCommands commands;
    private final KitmapMessages messages;
    private final KitmapScheduler scheduler;
    private final KitmapWorlds worlds;
    private final ListenerRegistrar listenerRegistrar;
    private KitmapTaskHandle itemClearTask;
    private boolean listenerRegistered;

    public KitmapService(
        KitmapSettings settings,
        KitmapTimers timers,
        KitmapClaims claims,
        KitmapCommands commands,
        KitmapMessages messages,
        KitmapScheduler scheduler,
        KitmapWorlds worlds,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.commands = Objects.requireNonNull(commands, "commands");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.worlds = Objects.requireNonNull(worlds, "worlds");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        if(!this.settings.kitmapModeEnabled()) return;

        if(this.settings.clearItemsEnabled()) {
            long interval = this.settings.clearItemsInterval() * 20L;
            this.itemClearTask = this.scheduler.runSyncTimer(0L, interval, this::clearItems);
        }

        this.timers.clearPvpProtections();
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.itemClearTask != null) {
            this.itemClearTask.cancel();
            this.itemClearTask = null;
        }

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    private void clearItems() {
        for(World world : this.worlds.worlds()) {
            List<Entity> entities = world.getEntities();

            this.scheduler.runAsync(() -> entities.forEach(entity -> {
                if(entity instanceof Item) {
                    entity.remove();
                }
            }));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if(!this.settings.disableItemDropInSafezone()) return;

        if(this.claims.isSafezone(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(this.messages.denyDropMessage());
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if(killer == null || !this.settings.killRewardEnabled()) return;

        for(String command : this.settings.killRewardCommands()) {
            this.commands.dispatchConsole(command.replace("<player>", killer.getName()));
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if(player.hasPlayedBefore()) return;

        Location spawn = this.settings.normalSpawn();
        player.teleport(spawn == null ? player.getWorld().getSpawnLocation() : spawn);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.timers.cancelTeleport(event.getPlayer());
    }
}
