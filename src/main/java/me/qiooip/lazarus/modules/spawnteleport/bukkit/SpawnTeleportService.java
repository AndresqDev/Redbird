package me.qiooip.lazarus.modules.spawnteleport.bukkit;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessage;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportProfiles;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Objects;

public final class SpawnTeleportService implements SpawnTeleportApi, Listener {

    private final SpawnTeleportSettings settings;
    private final SpawnTeleportProfiles profiles;
    private final SpawnTeleportTimers timers;
    private final SpawnTeleportMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public SpawnTeleportService(
        SpawnTeleportSettings settings,
        SpawnTeleportProfiles profiles,
        SpawnTeleportTimers timers,
        SpawnTeleportMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void startSpawnCreditsTeleport(Player player) {
        SpawnTeleportProfiles.Profile profile = this.profiles.profile(player);

        if(profile.spawnCredits() <= 0) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_CREDITS_NOT_ENOUGH_CREDITS));
            return;
        }

        this.startTeleportTimer(player, this.settings.spawnCreditsDelay(), () -> {
            profile.decrementSpawnCredits();
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_CREDITS_TELEPORTED)
                .replace("<amount>", String.valueOf(profile.spawnCredits())));
        });
    }

    @Override
    public void startKitmapSpawnTeleport(Player player) {
        this.startTeleportTimer(player, this.settings.kitmapDelay(), null);
    }

    private void startTeleportTimer(Player player, int delay, Runnable callable) {
        Location spawn = this.settings.normalSpawn();

        if(spawn == null) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_DOESNT_EXIST)
                .replace("<world>", player.getWorld().getName()));
            return;
        }

        if(this.timers.isActive(player)) {
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_ALREADY_TELEPORTING));
            return;
        }

        if(callable == null) {
            this.timers.activate(player, delay, spawn);
        } else {
            this.timers.activate(player, delay, spawn, callable);
        }

        player.sendMessage(this.messages.prefix() + this.messages.message(
            SpawnTeleportMessage.SPAWN_TELEPORT_STARTED).replace("<time>", String.valueOf(delay)));
    }

    private void checkPlayerMove(Player player, Location from, Location to) {
        if(from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ()) return;

        if(this.timers.isActive(player)) {
            this.timers.cancel(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_TELEPORT_CANCELLED_MOVED));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        this.checkPlayerMove(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        this.checkPlayerMove(event.getPlayer(), event.getFrom(), event.getTo());
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if(this.timers.isActive(player)) {
            this.timers.cancel(player);
            player.sendMessage(this.messages.prefix() + this.messages.message(
                SpawnTeleportMessage.SPAWN_TELEPORT_CANCELLED_DAMAGE));
        }
    }
}
