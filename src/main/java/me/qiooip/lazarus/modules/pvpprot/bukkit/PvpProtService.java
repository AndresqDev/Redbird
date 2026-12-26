package me.qiooip.lazarus.modules.pvpprot.bukkit;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtAttackers;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaim;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChange;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaimChangeReason;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClaims;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClock;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEotw;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEvents;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtItems;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtMessages;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtOwner;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtScheduler;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtSettings;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTags;
import me.qiooip.lazarus.modules.pvpprot.api.PvpProtTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class PvpProtService implements Listener {

    private final PvpProtSettings settings;
    private final PvpProtTimers timers;
    private final PvpProtAttackers attackers;
    private final PvpProtItems items;
    private final PvpProtMessages messages;
    private final PvpProtClaims claims;
    private final PvpProtEvents events;
    private final PvpProtScheduler scheduler;
    private final PvpProtClock clock;
    private final PvpProtEotw eotw;
    private final PvpProtTags tags;
    private final ListenerRegistrar listenerRegistrar;
    private final List<ItemStack> disabledItems;
    private final List<ItemStack> pickupDenyItems;
    private final Map<UUID, Long> messageDelays;
    private final Set<DamageCause> disabledDamageCauses;
    private boolean started;

    public PvpProtService(
        PvpProtSettings settings,
        PvpProtTimers timers,
        PvpProtAttackers attackers,
        PvpProtItems items,
        PvpProtMessages messages,
        PvpProtClaims claims,
        PvpProtEvents events,
        PvpProtScheduler scheduler,
        PvpProtClock clock,
        PvpProtEotw eotw,
        PvpProtTags tags,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.attackers = Objects.requireNonNull(attackers, "attackers");
        this.items = Objects.requireNonNull(items, "items");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.events = Objects.requireNonNull(events, "events");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.eotw = Objects.requireNonNull(eotw, "eotw");
        this.tags = Objects.requireNonNull(tags, "tags");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.disabledItems = new ArrayList<>(settings.disabledItems());
        this.pickupDenyItems = new ArrayList<>(settings.pickupDenyItems());
        this.messageDelays = new HashMap<>();
        this.disabledDamageCauses = EnumSet.of(DamageCause.DROWNING, DamageCause.SUFFOCATION,
            DamageCause.POISON, DamageCause.FIRE, DamageCause.FIRE_TICK);
    }

    public void start() {
        if(this.started) return;

        this.listenerRegistrar.register(this);
        this.events.bind(this::handleFactionClaimChange);
        this.started = true;
    }

    public void stop() {
        this.disabledItems.clear();
        this.pickupDenyItems.clear();
        this.messageDelays.clear();

        if(this.started) {
            this.events.unbind();
            this.listenerRegistrar.unregister(this);
            this.started = false;
        }
    }

    private void sendDelayedMessage(Player player, String message) {
        if(this.messageDelays.containsKey(player.getUniqueId()) && (this.messageDelays
            .get(player.getUniqueId()) - this.clock.currentTimeMillis() > 0)) return;

        player.sendMessage(message);
        this.messageDelays.put(player.getUniqueId(), this.clock.currentTimeMillis() + 3000L);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player attacker = this.attackers.getAttacker(event);
        if(attacker == null) return;

        Player victim = (Player) event.getEntity();

        if(this.timers.isActive(attacker) && attacker == victim) {
            event.setCancelled(true);
            return;
        }

        if(this.timers.isActive(attacker)) {
            event.setCancelled(true);
            attacker.sendMessage(this.messages.prefix() + this.messages.pvpDenyVictim());
            return;
        }

        if(this.timers.isActive(victim)) {
            event.setCancelled(true);
            attacker.sendMessage(this.messages.prefix() + this.messages.pvpDenyAttacker()
                .replace("<name>", victim.getName()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if(!this.timers.isActive(player)) return;

        if(this.disabledDamageCauses.contains(event.getCause())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(!this.timers.isActive(player)) return;

        event.setFoodLevel(20);
        player.setSaturation(20.0F);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(event.useInteractedBlock() == Result.DENY && event.useItemInHand() == Result.DENY) return;

        if(!event.hasItem() || event.getPlayer().isOp()) return;
        if(!this.timers.isActive(event.getPlayer())) return;

        Action action = event.getAction();
        if(action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        boolean shouldCancel = false;

        for(ItemStack disabledItem : this.disabledItems) {
            if(disabledItem.getType() != event.getItem().getType()) continue;
            if(disabledItem.getDurability() != event.getItem().getDurability()) continue;

            shouldCancel = true;
            break;
        }

        if(shouldCancel) {
            event.setCancelled(true);

            event.getPlayer().sendMessage(this.messages.prefix() + this.messages.itemDenyMessage()
                .replace("<item>", this.items.getItemName(event.getItem())));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if(event.getPlayer().isOp() || !this.timers.isActive(event.getPlayer())) return;

        boolean shouldCancel = false;

        for(ItemStack disabledItem : this.pickupDenyItems) {
            if(disabledItem.getType() != event.getItem().getItemStack().getType()) continue;
            if(disabledItem.getDurability() != event.getItem().getItemStack().getDurability()) continue;

            shouldCancel = true;
            break;
        }

        if(shouldCancel) {
            event.setCancelled(true);
        }
    }

    private void handleFactionClaimChange(PvpProtClaimChange event) {
        if(event.reason() != PvpProtClaimChangeReason.CLAIM && event.factionSafezone()) {
            this.scheduler.runSync(() -> {
                for(PvpProtClaim claim : event.claims()) {
                    for(Player player : claim.players()) {
                        this.timers.pause(player, false);
                    }
                }
            });
            return;
        }

        for(PvpProtClaim claim : event.claims()) {
            PvpProtOwner owner = claim.owner();

            for(Player player : claim.players()) {
                if(!this.timers.isActive(player)) continue;

                if(owner.isSafezone()) {
                    this.timers.pause(player, true);
                    continue;
                }

                if(!owner.cancelsEntrance(player)) continue;

                Location safeLocation = claim.safeLocation();
                safeLocation.setPitch(player.getLocation().getPitch());
                safeLocation.setYaw(player.getLocation().getYaw());

                player.teleport(safeLocation);
                player.sendMessage(this.messages.factionPrefix() + this.messages.teleportDueToClaim());
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;

        this.timers.pause(event.getPlayer(), this.claims.isSafezoneAt(event.getPlayer()));
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if(event.getCause() != TeleportCause.END_PORTAL || !this.settings.disableEndEntry()) return;
        if(event.getFrom().getWorld().getEnvironment() != Environment.NORMAL) return;
        if(!this.timers.isActive(event.getPlayer())) return;

        event.setCancelled(true);
        this.sendDelayedMessage(event.getPlayer(), this.messages.prefix()
            + this.messages.endPortalTeleportDeny());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;

        if(!this.claims.cancelsPvpTimerEntrance(event.getTo(), event.getPlayer())) return;

        if(event.getCause() == TeleportCause.ENDER_PEARL) {
            this.timers.cancelEnderPearlTimer(event.getPlayer());
            this.tags.markEnderpearlRefund(event.getPlayer());
        }

        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.denyTeleport());
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        if(!this.timers.isActive(event.getPlayer())) return;

        if(!this.claims.cancelsPvpTimerEntrance(event.getTo(), event.getPlayer())) return;

        event.setTo(event.getFrom());
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if(this.settings.kitmapModeEnabled() && !this.settings.kitmapPvpTimerEnabled()) return;

        Player player = event.getPlayer();
        this.timers.activate(player, event.getRespawnLocation());

        Location oldLocation = player.getLocation();

        this.scheduler.runSync(() -> {
            PvpProtClaim claim = this.claims.claimAt(event.getRespawnLocation());
            if(claim == null || !claim.owner().cancelsEntrance(player)) return;

            Location safeLocation = claim.safeLocation();
            safeLocation.setPitch(oldLocation.getPitch());
            safeLocation.setYaw(oldLocation.getYaw());

            player.teleport(safeLocation);
            player.sendMessage(this.messages.prefix() + this.messages.denyTeleport());
        });
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if(this.settings.kitmapModeEnabled() && !this.settings.kitmapPvpTimerEnabled()) return;

        this.timers.cancel(event.getEntity());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if(this.settings.kitmapModeEnabled() && !this.settings.kitmapPvpTimerEnabled()) return;

        Player player = event.getPlayer();

        if(this.eotw.isActive() && this.timers.isActive(player)) {
            this.timers.cancel(player);
            player.sendMessage(this.messages.prefix() + this.messages.eotwPvpTimerDisabled());
            return;
        }

        if(!player.hasPlayedBefore()) {
            Location spawn = this.settings.worldSpawn(Environment.NORMAL);
            player.teleport(spawn == null ? player.getWorld().getSpawnLocation() : spawn);

            this.timers.activate(player, player.getLocation());
            return;
        }

        if(!this.claims.isSafezoneAt(player)) {
            this.timers.pause(player, false);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.timers.pause(event.getPlayer(), true);
        this.messageDelays.remove(event.getPlayer().getUniqueId());
    }
}
