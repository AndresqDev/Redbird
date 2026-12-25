package me.qiooip.lazarus.modules.combattag.bukkit;

import me.qiooip.lazarus.modules.combattag.api.CombatTagApi;
import me.qiooip.lazarus.modules.combattag.api.CombatTagAttackers;
import me.qiooip.lazarus.modules.combattag.api.CombatTagClock;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessage;
import me.qiooip.lazarus.modules.combattag.api.CombatTagMessages;
import me.qiooip.lazarus.modules.combattag.api.CombatTagSettings;
import me.qiooip.lazarus.modules.combattag.api.CombatTagTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Material;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class CombatTagService implements CombatTagApi, Listener {

    private final CombatTagSettings settings;
    private final CombatTagTimers timers;
    private final CombatTagAttackers attackers;
    private final CombatTagClock clock;
    private final CombatTagMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<UUID, Long> messageDelays;
    private boolean listenerRegistered;

    public CombatTagService(
        CombatTagSettings settings,
        CombatTagTimers timers,
        CombatTagAttackers attackers,
        CombatTagClock clock,
        CombatTagMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.attackers = Objects.requireNonNull(attackers, "attackers");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.messageDelays = new HashMap<>();
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.messageDelays.clear();
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    public void clear() {
        this.messageDelays.clear();
    }

    private void sendDelayedMessage(Player player, String message) {
        if(this.messageDelays.containsKey(player.getUniqueId()) && (this.messageDelays
            .get(player.getUniqueId()) - this.clock.currentTimeMillis() > 0)) return;

        player.sendMessage(message);
        this.messageDelays.put(player.getUniqueId(), this.clock.currentTimeMillis() + 3000L);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        Player attacker = this.attackers.getAttacker(event);

        if(attacker == null || attacker.isDead() || player.isDead()) return;
        if(attacker == player && event.getCause() == DamageCause.FALL) return;

        this.timers.activate(attacker);
        this.timers.activate(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;

        if(this.settings.disabledCommands().stream().noneMatch(command -> event
            .getMessage().toLowerCase().startsWith(command.toLowerCase()))) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            CombatTagMessage.COMBAT_TAG_COMMAND_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;
        if(this.settings.breakBlocks()) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            CombatTagMessage.COMBAT_TAG_BLOCK_BREAK_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;
        if(this.settings.placeBlocks()) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            CombatTagMessage.COMBAT_TAG_BLOCK_PLACE_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if(event.getCause() != TeleportCause.END_PORTAL || !this.settings.disableEndEntry()) return;
        if(event.getFrom().getWorld().getEnvironment() != Environment.NORMAL) return;
        if(!this.timers.isActive(event.getPlayer())) return;

        event.setCancelled(true);
        this.sendDelayedMessage(event.getPlayer(), this.messages.prefix() + this.messages.message(
            CombatTagMessage.COMBAT_TAG_END_PORTAL_TELEPORT_DENY));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK || !this.settings.disableEnderchests()) return;
        if(event.getClickedBlock().getType() != Material.ENDER_CHEST) return;
        if(!this.timers.isActive(event.getPlayer())) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            CombatTagMessage.COMBAT_TAG_ENDERCHEST_DENY));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        this.timers.cancel(event.getPlayer());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.messageDelays.remove(event.getPlayer().getUniqueId());
    }
}
