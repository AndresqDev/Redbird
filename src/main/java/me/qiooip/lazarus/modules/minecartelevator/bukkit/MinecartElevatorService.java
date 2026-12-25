package me.qiooip.lazarus.modules.minecartelevator.bukkit;

import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorClaims;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorMessages;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorScheduler;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorSettings;
import me.qiooip.lazarus.modules.minecartelevator.api.MinecartElevatorTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;

import java.util.Objects;

public final class MinecartElevatorService implements Listener {

    private final MinecartElevatorSettings settings;
    private final MinecartElevatorClaims claims;
    private final MinecartElevatorTimers timers;
    private final MinecartElevatorMessages messages;
    private final MinecartElevatorScheduler scheduler;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public MinecartElevatorService(
        MinecartElevatorSettings settings,
        MinecartElevatorClaims claims,
        MinecartElevatorTimers timers,
        MinecartElevatorMessages messages,
        MinecartElevatorScheduler scheduler,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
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

    private void teleport(Player player, Location location) {
        if(this.settings.ownClaimOnly() && !this.claims.isOwnClaim(player, location)) {
            player.sendMessage(this.messages.ownClaimOnlyMessage());
            return;
        }

        if(this.settings.disabledInCombat() && this.timers.isCombatTagged(player)) {
            player.sendMessage(this.messages.denyCombatMessage());
            return;
        }

        location.add(0, 1, 0);

        for(int i = location.getBlockY(); i < location.getWorld().getMaxHeight();
            i++, location.add(0, 1, 0)) {
            Material plusOne = location.getBlock().getRelative(BlockFace.UP).getType();
            Material plusTwo = location.getBlock().getRelative(BlockFace.UP, 2).getType();

            if(plusOne != Material.AIR || plusTwo != Material.AIR) continue;
            if(!location.getBlock().getType().isSolid()) continue;

            player.teleport(location.add(0, 1, 0).setDirection(player.getLocation().getDirection()));
            return;
        }

        player.sendMessage(this.messages.noValidLocationMessage());
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleEnter(VehicleEnterEvent event) {
        if(!this.settings.enabled()) return;
        if(!(event.getVehicle() instanceof Minecart) || !(event.getEntered() instanceof Player)) return;

        Player player = (Player) event.getEntered();
        if(!player.isSneaking()) return;

        Location location = event.getVehicle().getLocation();
        if(location.getBlock().getType() != Material.FENCE_GATE) return;

        event.setCancelled(true);

        location.setY(location.getBlockY());
        this.teleport(player, location.clone());
    }

    @EventHandler(ignoreCancelled = true)
    public void onVehicleExit(VehicleExitEvent event) {
        if(!this.settings.enabled()) return;
        if(!(event.getVehicle() instanceof Minecart) || !(event.getExited() instanceof Player)) return;

        Player player = (Player) event.getExited();

        Location location = event.getVehicle().getLocation();
        if(location.getBlock().getType() != Material.FENCE_GATE) return;

        location.setY(location.getBlockY());
        this.scheduler.runSync(() -> this.teleport(player, location.clone()));
    }
}
