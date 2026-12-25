package me.qiooip.lazarus.modules.logout.bukkit;

import me.qiooip.lazarus.modules.logout.api.LogoutApi;
import me.qiooip.lazarus.modules.logout.api.LogoutMessage;
import me.qiooip.lazarus.modules.logout.api.LogoutMessages;
import me.qiooip.lazarus.modules.logout.api.LogoutTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

import java.util.Objects;

public final class LogoutService implements LogoutApi, Listener {

    private final LogoutMessages messages;
    private final LogoutTimers timers;
    private final ListenerRegistrar listenerRegistrar;
    private boolean listenerRegistered;

    public LogoutService(
        LogoutMessages messages,
        LogoutTimers timers,
        ListenerRegistrar listenerRegistrar
    ) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.timers = Objects.requireNonNull(timers, "timers");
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

    private void checkPlayerMove(Player player, Location from, Location to) {
        if(!this.isActive(player)) return;
        if(from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ()) return;

        this.timers.cancel(player);
        player.sendMessage(this.messages.prefix() + this.messages.message(
            LogoutMessage.LOGOUT_TELEPORT_CANCELLED_MOVED));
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
    public void onPlayerDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(!this.isActive(player)) return;

        this.timers.cancel(player);
        player.sendMessage(this.messages.prefix() + this.messages.message(
            LogoutMessage.LOGOUT_TELEPORT_CANCELLED_DAMAGED));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if(!this.isActive(event.getPlayer())) return;

        this.timers.cancel(event.getPlayer());
    }

    @Override
    public boolean isActive(Player player) {
        return this.timers.isActive(player);
    }

    @Override
    public void activate(Player player) {
        this.timers.activate(player);
    }

    @Override
    public void cancel(Player player) {
        this.timers.cancel(player);
    }
}
