package me.qiooip.lazarus.modules.freeze.bukkit;

import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.api.FreezeAttackers;
import me.qiooip.lazarus.modules.freeze.api.FreezeBroadcasts;
import me.qiooip.lazarus.modules.freeze.api.FreezeEffects;
import me.qiooip.lazarus.modules.freeze.api.FreezeEvents;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessages;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduledTask;
import me.qiooip.lazarus.modules.freeze.api.FreezeScheduler;
import me.qiooip.lazarus.modules.freeze.api.FreezeScope;
import me.qiooip.lazarus.modules.freeze.api.FreezeServer;
import me.qiooip.lazarus.modules.freeze.api.FreezeSettings;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class FreezeService implements FreezeApi, Listener {

    private final FreezeSettings settings;
    private final FreezeMessages messages;
    private final FreezeEvents events;
    private final FreezeBroadcasts broadcasts;
    private final FreezeServer server;
    private final FreezeScheduler scheduler;
    private final FreezeEffects effects;
    private final FreezeAttackers attackers;
    private final ListenerRegistrar listenerRegistrar;
    private final Map<UUID, FrozenTask> frozen = new HashMap<>();

    private boolean freezeAll;
    private boolean listenerRegistered;

    public FreezeService(
        FreezeSettings settings,
        FreezeMessages messages,
        FreezeEvents events,
        FreezeBroadcasts broadcasts,
        FreezeServer server,
        FreezeScheduler scheduler,
        FreezeEffects effects,
        FreezeAttackers attackers,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.events = Objects.requireNonNull(events, "events");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.attackers = Objects.requireNonNull(attackers, "attackers");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.frozen.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void toggleFreeze(CommandSender sender, Player target) {
        if(this.isFrozen(target)) {
            this.unfreezePlayer(sender, target);
            return;
        }

        this.freezePlayer(sender, target);
    }

    private void freezePlayer(CommandSender sender, Player target) {
        if(this.events.fireFreeze(sender, target, FreezeScope.PLAYER)) return;

        this.frozen.put(target.getUniqueId(), new FrozenTask(target));

        target.setWalkSpeed(0F);
        target.setFoodLevel(0);
        target.setSprinting(false);
        target.setAllowFlight(false);
        target.setFlying(false);
        target.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, 128));

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(
            FreezeMessage.FREEZE_FREEZED_STAFF_MESSAGE)
            .replace("<target>", target.getName())
            .replace("<player>", sender.getName()));
    }

    private void unfreezePlayer(CommandSender sender, Player target) {
        if(this.freezeAll) return;
        if(this.events.fireUnfreeze(sender, target, FreezeScope.PLAYER)) return;

        this.frozen.remove(target.getUniqueId()).cancel();

        target.setWalkSpeed(0.2F);
        target.setFoodLevel(20);
        target.removePotionEffect(PotionEffectType.JUMP);

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(
            FreezeMessage.FREEZE_UNFREEZED_STAFF_MESSAGE)
            .replace("<target>", target.getName())
            .replace("<player>", sender.getName()));

        target.sendMessage(this.messages.prefix() + this.messages.message(
            FreezeMessage.FREEZE_UNFREEZED_MESSAGE_TARGET).replace("<player>", sender.getName()));
    }

    @Override
    public void toggleFreezeAll(CommandSender sender) {
        if(this.freezeAll) {
            this.unfreezeAll(sender);
        } else {
            this.freezeAll(sender);
        }
    }

    private void freezeAllPlayer(Player player) {
        if(player.hasPermission("lazarus.staff")) return;
        if(this.events.fireFreeze(this.server.getConsoleSender(), player, FreezeScope.SERVER)) return;

        this.frozen.put(player.getUniqueId(), null);

        player.setWalkSpeed(0F);
        player.setFoodLevel(0);
        player.setSprinting(false);
        player.setAllowFlight(false);
        player.setFlying(false);

        this.effects.addServerEffect(player, new PotionEffect(PotionEffectType.JUMP, Integer.MAX_VALUE, 128));
    }

    private void freezeAll(CommandSender sender) {
        this.server.getOnlinePlayers().forEach(this::freezeAllPlayer);

        this.freezeAll = true;
        this.broadcasts.sendMessage(this.messages.message(FreezeMessage.FREEZE_FREEZED_ALL)
            .replace("<player>", sender.getName()));
    }

    private void unfreezeAll(CommandSender sender) {
        this.server.getOnlinePlayers().forEach(player -> {
            if(!this.isFrozen(player)) return;
            if(this.events.fireUnfreeze(this.server.getConsoleSender(), player, FreezeScope.SERVER)) return;

            this.frozen.remove(player.getUniqueId());
            player.setWalkSpeed(0.2F);
            player.setFoodLevel(20);
            player.removePotionEffect(PotionEffectType.JUMP);
        });

        this.freezeAll = false;
        this.broadcasts.sendMessage(this.messages.message(FreezeMessage.FREEZE_UNFREEZED_ALL)
            .replace("<player>", sender.getName()));
    }

    @Override
    public boolean isFrozen(Player player) {
        return this.frozen.containsKey(player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        Player attacker = this.attackers.getAttacker(event);
        if(attacker == null) return;

        if(this.isFrozen(attacker)) {
            event.setCancelled(true);

            attacker.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.FREEZE_PVP_DENY_MESSAGE_DAMAGER));
            return;
        }

        if(this.isFrozen(player)) {
            event.setCancelled(true);

            attacker.sendMessage(this.messages.prefix() + this.messages.message(
                FreezeMessage.FREEZE_PVP_DENY_MESSAGE_VICTIM).replace("<player>", player.getName()));
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if(this.isFrozen(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();

        if(this.isFrozen(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if(!this.isFrozen(event.getPlayer())) return;

        if(this.settings.disabledCommands().stream().noneMatch(command -> event
            .getMessage().toLowerCase().startsWith(command.toLowerCase()))) return;

        event.setCancelled(true);
        event.getPlayer().sendMessage(this.messages.prefix() + this.messages.message(
            FreezeMessage.FREEZE_DISABLED_COMMAND_MESSAGE));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if(this.isFrozen(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(this.isFrozen(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if(this.isFrozen((Player) event.getWhoClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemDrop(PlayerDropItemEvent event) {
        if(this.isFrozen(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPickupItem(PlayerPickupItemEvent event) {
        if(this.isFrozen(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if(this.freezeAll) {
            this.freezeAllPlayer(event.getPlayer());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if(!this.isFrozen(player)) return;

        player.setWalkSpeed(0.2F);
        player.setFoodLevel(20);
        player.removePotionEffect(PotionEffectType.JUMP);

        if(!this.freezeAll) {
            this.frozen.get(player.getUniqueId()).cancel();
        }

        this.frozen.remove(player.getUniqueId());

        this.broadcasts.sendStaffMessage(this.messages.prefix() + this.messages.message(
            FreezeMessage.FREEZE_QUIT_WHEN_FROZEN).replace("<player>", player.getName()));
    }

    private final class FrozenTask implements Runnable {

        private final UUID uuid;
        private final FreezeScheduledTask task;

        private FrozenTask(Player player) {
            this.uuid = player.getUniqueId();
            this.task = FreezeService.this.scheduler.runAsyncTimer(this, 0L,
                FreezeService.this.settings.messageInterval() * 20L);
        }

        private void cancel() {
            this.task.cancel();
        }

        @Override
        public void run() {
            Player player = FreezeService.this.server.getPlayer(this.uuid);

            if(player != null) {
                FreezeService.this.messages.frozenMessageLines().forEach(player::sendMessage);
            }
        }
    }
}
