package me.qiooip.lazarus.modules.sotw.bukkit;

import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.sotw.api.SotwAttackers;
import me.qiooip.lazarus.modules.sotw.api.SotwBroadcasts;
import me.qiooip.lazarus.modules.sotw.api.SotwClaims;
import me.qiooip.lazarus.modules.sotw.api.SotwItems;
import me.qiooip.lazarus.modules.sotw.api.SotwMessages;
import me.qiooip.lazarus.modules.sotw.api.SotwPlayers;
import me.qiooip.lazarus.modules.sotw.api.SotwScheduler;
import me.qiooip.lazarus.modules.sotw.api.SotwScoreboard;
import me.qiooip.lazarus.modules.sotw.api.SotwSettings;
import me.qiooip.lazarus.modules.sotw.api.SotwSpawns;
import me.qiooip.lazarus.modules.sotw.api.SotwTime;
import me.qiooip.lazarus.modules.sotw.api.SotwTimers;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class SotwService implements SotwApi, Listener {

    private static final Set<Material> AUTO_INVENTORY_MATERIALS = Collections.unmodifiableSet(EnumSet.of(
        Material.STONE, Material.COBBLESTONE, Material.DIRT, Material.GRASS, Material.SAND,
        Material.SOUL_SAND, Material.COAL_ORE, Material.DIAMOND_ORE, Material.EMERALD_ORE,
        Material.GLOWING_REDSTONE_ORE, Material.GOLD_ORE, Material.IRON_ORE, Material.LAPIS_ORE,
        Material.QUARTZ_ORE, Material.REDSTONE_ORE, Material.NETHERRACK));

    private final SotwSettings settings;
    private final SotwTimers timers;
    private final SotwTime time;
    private final SotwClaims claims;
    private final SotwPlayers players;
    private final SotwScoreboard scoreboard;
    private final SotwBroadcasts broadcasts;
    private final SotwScheduler scheduler;
    private final SotwItems items;
    private final SotwSpawns spawns;
    private final SotwAttackers attackers;
    private final SotwMessages messages;
    private final ListenerRegistrar listenerRegistrar;
    private final Set<UUID> sotwEnabledPlayers;
    private boolean hidePlayers;
    private boolean listenerRegistered;

    public SotwService(
        SotwSettings settings,
        SotwTimers timers,
        SotwTime time,
        SotwClaims claims,
        SotwPlayers players,
        SotwScoreboard scoreboard,
        SotwBroadcasts broadcasts,
        SotwScheduler scheduler,
        SotwItems items,
        SotwSpawns spawns,
        SotwAttackers attackers,
        SotwMessages messages,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.time = Objects.requireNonNull(time, "time");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.players = Objects.requireNonNull(players, "players");
        this.scoreboard = Objects.requireNonNull(scoreboard, "scoreboard");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.items = Objects.requireNonNull(items, "items");
        this.spawns = Objects.requireNonNull(spawns, "spawns");
        this.attackers = Objects.requireNonNull(attackers, "attackers");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.hidePlayers = settings.hidePlayersDefault();
        this.sotwEnabledPlayers = new HashSet<>();
    }

    public void start() {
        if(this.listenerRegistered) return;

        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
    }

    public void stop() {
        this.sotwEnabledPlayers.clear();

        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
    }

    @Override
    public void startSotwTimer(CommandSender sender, int time) {
        if(this.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.alreadyRunning());
            return;
        }

        if(this.hidePlayers) {
            this.scheduler.runAsync(() -> this.toggleSotwInvisibility(null, true));
        }

        this.timers.activate(time);
        this.scoreboard.updateAll();
        this.broadcasts.broadcast(this.messages.started().replace("<time>", this.time.formatTime(time)));
    }

    @Override
    public void stopSotwTimer(CommandSender sender) {
        if(!this.isActive()) {
            sender.sendMessage(this.messages.prefix() + this.messages.notRunning());
            return;
        }

        this.sotwEnabledPlayers.clear();
        this.scheduler.runAsync(this::showSotwInvisiblePlayers);
        this.scoreboard.updateAll();
        this.timers.cancel();
        this.broadcasts.broadcast(this.messages.ended());
    }

    @Override
    public boolean isActive() {
        return this.timers.isActive();
    }

    @Override
    public boolean isPlayerSotwEnabled(Player player) {
        return this.sotwEnabledPlayers.contains(player.getUniqueId());
    }

    @Override
    public boolean isUnderSotwProtection(Player player) {
        return this.isActive() && !this.isPlayerSotwEnabled(player);
    }

    @Override
    public void enableSotwForPlayer(Player player) {
        if(!this.isActive()) {
            player.sendMessage(this.messages.prefix() + this.messages.notRunning());
            return;
        }

        if(this.sotwEnabledPlayers.contains(player.getUniqueId())) {
            player.sendMessage(this.messages.prefix() + this.messages.alreadyEnabled());
            return;
        }

        this.scoreboard.update(player);
        this.sotwEnabledPlayers.add(player.getUniqueId());
        player.sendMessage(this.messages.prefix() + this.messages.enabled());
    }

    @Override
    public void showSotwInvisiblePlayers() {
        for(Player player : this.players.onlinePlayers()) {
            for(Player online : this.players.onlinePlayers()) {
                if(this.players.isVanished(online)) continue;

                this.players.show(player, online);
            }
        }
    }

    @Override
    public void toggleSotwInvisibility(CommandSender sender, Boolean hide) {
        this.hidePlayers = hide != null ? hide : !this.hidePlayers;

        if(this.hidePlayers) {
            for(Player player : this.players.onlinePlayers()) {
                for(Player online : this.players.onlinePlayers()) {
                    if(this.players.isVanished(online)) continue;
                    if(!this.claims.isSafezone(online.getLocation())) continue;

                    this.players.hide(player, online);
                }
            }
        } else {
            for(Player player : this.players.onlinePlayers()) {
                for(Player online : this.players.onlinePlayers()) {
                    if(this.players.isVanished(online)) continue;

                    this.players.show(player, online);
                }
            }
        }

        if(sender != null) {
            sender.sendMessage(this.messages.prefix() + (this.hidePlayers
                ? this.messages.hidePlayersEnabled() : this.messages.hidePlayersDisabled()));
        }
    }

    private void toggleSotwInvisibility(Player player, Location destination) {
        if(this.players.isVanished(player)) return;

        if(this.claims.isSafezone(destination)) {
            for(Player online : this.players.onlinePlayers()) {
                this.players.hide(online, player);
            }
        } else {
            for(Player online : this.players.onlinePlayers()) {
                this.players.show(online, player);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if(!this.isActive()) return;

        Location from = event.getFrom();
        Location to = event.getTo();

        if(from.getBlockX() == to.getBlockX()
            && from.getBlockY() == to.getBlockY()
            && from.getBlockZ() == to.getBlockZ()) return;

        if(!this.claims.isSameFaction(from, to) && this.hidePlayers) {
            this.toggleSotwInvisibility(event.getPlayer(), to);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if(!this.isActive()) return;

        Location from = event.getFrom();
        Location to = event.getTo();

        if(!this.claims.isSameFaction(from, to) && this.hidePlayers) {
            this.toggleSotwInvisibility(event.getPlayer(), to);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if(!this.isActive()) return;

        Player killer = event.getEntity().getKiller();
        if(killer == null) return;

        Location location = event.getEntity().getLocation();
        List<ItemStack> drops = event.getDrops();

        if(killer.getInventory().firstEmpty() == -1) {
            for(ItemStack drop : drops) {
                location.getWorld().dropItemNaturally(location, drop);
            }
        } else {
            for(ItemStack drop : drops) {
                killer.getInventory().addItem(drop);
            }
        }

        drops.clear();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(!this.isActive() || event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        Block block = event.getBlock();
        if(!AUTO_INVENTORY_MATERIALS.contains(block.getType())) return;

        Player player = event.getPlayer();
        ItemStack item = player.getItemInHand();
        this.items.damageItemInHand(player);

        List<ItemStack> drops = this.items.blockDrops(item, block);

        if(player.getInventory().firstEmpty() == -1) {
            for(ItemStack drop : drops) {
                block.getWorld().dropItemNaturally(block.getLocation(), drop);
            }
        } else {
            for(ItemStack drop : drops) {
                player.getInventory().addItem(drop);
            }
        }

        if(!this.items.hasEnchantment(item, Enchantment.SILK_TOUCH)) {
            player.giveExp(event.getExpToDrop());
        }

        if(!this.items.isOre(block.getType()) || !this.items.hasEnchantment(item, Enchantment.SILK_TOUCH)) {
            this.items.increaseMineBlockStatistic(player, block.getType());
        }

        block.setType(Material.AIR);
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPlayerDamage(EntityDamageEvent event) {
        if(!this.isActive()) return;
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        if(this.sotwEnabledPlayers.contains(player.getUniqueId())) return;

        if(event.getCause() == DamageCause.VOID) {
            Location endSpawn = this.settings.worldSpawn(player.getWorld().getEnvironment());

            player.teleport(endSpawn == null ? player.getWorld().getSpawnLocation() : endSpawn);
            player.sendMessage(this.messages.prefix() + this.messages.voidFix());
        }

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if(!this.isActive() || !(event.getEntity() instanceof Player)) return;

        Player damager = this.attackers.getAttacker(event);
        if(damager == null) return;

        Player victim = (Player) event.getEntity();
        if(this.isPlayerSotwEnabled(victim) && this.isPlayerSotwEnabled(damager)) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if(!this.isActive() || !this.settings.spawnMobsFromSpawnersOnly()) return;

        SpawnReason reason = event.getSpawnReason();
        if(this.spawns.isAllowedSpawnReason(reason)) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if(!this.isActive() || !this.hidePlayers) return;

        for(Player online : this.players.onlinePlayers()) {
            if(!this.claims.isSafezone(online.getLocation())) continue;

            this.players.hide(event.getPlayer(), online);
        }

        this.toggleSotwInvisibility(event.getPlayer(), event.getPlayer().getLocation());
    }
}
