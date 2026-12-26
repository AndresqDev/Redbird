package me.qiooip.lazarus.modules.dynamic.bukkit;

import me.qiooip.lazarus.modules.dynamic.api.DynamicBroadcasts;
import me.qiooip.lazarus.modules.dynamic.api.DynamicChat;
import me.qiooip.lazarus.modules.dynamic.api.DynamicClaims;
import me.qiooip.lazarus.modules.dynamic.api.DynamicColors;
import me.qiooip.lazarus.modules.dynamic.api.DynamicEvents;
import me.qiooip.lazarus.modules.dynamic.api.DynamicItems;
import me.qiooip.lazarus.modules.dynamic.api.DynamicKick;
import me.qiooip.lazarus.modules.dynamic.api.DynamicMessages;
import me.qiooip.lazarus.modules.dynamic.api.DynamicProfiles;
import me.qiooip.lazarus.modules.dynamic.api.DynamicRandom;
import me.qiooip.lazarus.modules.dynamic.api.DynamicRuntime;
import me.qiooip.lazarus.modules.dynamic.api.DynamicScheduler;
import me.qiooip.lazarus.modules.dynamic.api.DynamicServer;
import me.qiooip.lazarus.modules.dynamic.api.DynamicSettings;
import me.qiooip.lazarus.modules.dynamic.api.DynamicTimers;
import me.qiooip.lazarus.modules.dynamic.api.DynamicTransfer;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.CreatureSpawner;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Objects;

public final class DynamicService implements Listener {

    private static final String SIGN_COLOR_PERMISSION = "lazarus.sign.color";
    private static final String STAFF_PERMISSION = "lazarus.staff";
    private static final String COMMAND_COOLDOWN_BYPASS = "lazarus.command.cooldown.bypass";
    private static final String JOIN_FULL_SERVER_PERMISSION = "lazarus.joinfullserver";
    private static final String VANISH_ON_JOIN_PERMISSION = "lazarus.vanish.onjoin";

    private final DynamicSettings settings;
    private final DynamicMessages messages;
    private final DynamicClaims claims;
    private final DynamicRuntime runtime;
    private final DynamicItems items;
    private final DynamicScheduler scheduler;
    private final DynamicProfiles profiles;
    private final DynamicTimers timers;
    private final DynamicRandom random;
    private final DynamicTransfer transfer;
    private final DynamicServer server;
    private final DynamicBroadcasts broadcasts;
    private final DynamicColors colors;
    private final DynamicChat chat;
    private final DynamicEvents events;
    private final ListenerRegistrar listenerRegistrar;
    private boolean started;

    public DynamicService(
        DynamicSettings settings,
        DynamicMessages messages,
        DynamicClaims claims,
        DynamicRuntime runtime,
        DynamicItems items,
        DynamicScheduler scheduler,
        DynamicProfiles profiles,
        DynamicTimers timers,
        DynamicRandom random,
        DynamicTransfer transfer,
        DynamicServer server,
        DynamicBroadcasts broadcasts,
        DynamicColors colors,
        DynamicChat chat,
        DynamicEvents events,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.runtime = Objects.requireNonNull(runtime, "runtime");
        this.items = Objects.requireNonNull(items, "items");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.profiles = Objects.requireNonNull(profiles, "profiles");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.random = Objects.requireNonNull(random, "random");
        this.transfer = Objects.requireNonNull(transfer, "transfer");
        this.server = Objects.requireNonNull(server, "server");
        this.broadcasts = Objects.requireNonNull(broadcasts, "broadcasts");
        this.colors = Objects.requireNonNull(colors, "colors");
        this.chat = Objects.requireNonNull(chat, "chat");
        this.events = Objects.requireNonNull(events, "events");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
    }

    public void start() {
        if(this.started) return;

        this.runtime.resetWeatherDurations();
        this.runtime.installListeners();
        this.listenerRegistrar.register(this);
        this.events.bindKickListener(this::handleKick);
        this.started = true;
    }

    public void stop() {
        if(!this.started) return;

        this.events.unbindKickListener();
        this.listenerRegistrar.unregister(this);
        this.started = false;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemDamage(PlayerItemDamageEvent event) {
        if(!this.settings.reducedDurabilityLossEnabled()) return;
        if(!this.settings.reducedDurabilityMaterials().contains(event.getItem().getType())) return;
        if(this.random.nextInt(100) > this.settings.reducedDurabilityPercentage()) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if(this.settings.removeEmptyBottleOnPotionUse()
            && event.getItem().getType() == Material.POTION) {
            if(event.getItem().getDurability() == 0) return;

            this.scheduler.runSync(() -> this.items.removeOneItem(event.getPlayer()));
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractGlitch(PlayerInteractEvent event) {
        if(!event.hasItem() || event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Material blockType = event.getClickedBlock().getType();
        if(blockType != Material.FENCE && blockType != Material.NETHER_FENCE
            && blockType != Material.CAULDRON) return;

        ItemStack item = event.getItem();

        if(item.getType() != Material.POTION && item.getType() != Material.BOW
            && !item.getType().isEdible() && !item.getType().name().endsWith("SWORD")) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if(event.isCancelled() && !player.getAllowFlight()) {
            if(player.getLocation().getBlockY() <= block.getLocation().getBlockY()) return;
            if(this.claims.isKothOrConquestAt(block)) return;

            player.setVelocity(new Vector(0, -0.5, 0));
            return;
        }

        if(!event.isCancelled() && block.getType() == Material.MOB_SPAWNER) {
            switch(block.getWorld().getEnvironment()) {
                case NETHER: {
                    if(!this.settings.denySpawnerPlaceNether() || player.isOp()) return;

                    event.setCancelled(true);
                    player.sendMessage(this.messages.prefix() + this.messages.spawnerPlaceNether());
                    return;
                }
                case THE_END: {
                    if(!this.settings.denySpawnerPlaceEnd() || player.isOp()) return;

                    event.setCancelled(true);
                    player.sendMessage(this.messages.prefix() + this.messages.spawnerPlaceEnd());
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSpawnerPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if(item == null || item.getType() != Material.MOB_SPAWNER) return;

        CreatureSpawner spawner = (CreatureSpawner) event.getBlock().getState();

        if(!this.runtime.isSpigot18()) {
            spawner.setSpawnedType(this.items.spawnerTypeFromDurability(item.getDurability()));
            spawner.update();
            return;
        }

        BlockStateMeta blockStateMeta = (BlockStateMeta) item.getItemMeta();
        CreatureSpawner creatureSpawner = (CreatureSpawner) blockStateMeta.getBlockState();

        spawner.setSpawnedType(creatureSpawner.getSpawnedType());
        spawner.update();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if(event.getBlock().getType() != Material.MOB_SPAWNER) return;

        Player player = event.getPlayer();

        switch(event.getBlock().getWorld().getEnvironment()) {
            case NETHER: {
                if(!this.settings.denySpawnerBreakNether() || player.isOp()) return;

                event.setCancelled(true);
                player.sendMessage(this.messages.prefix() + this.messages.spawnerBreakNether());
                break;
            }
            case THE_END: {
                if(!this.settings.denySpawnerBreakEnd() || player.isOp()) return;

                event.setCancelled(true);
                player.sendMessage(this.messages.prefix() + this.messages.spawnerBreakEnd());
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBedBombing(PlayerInteractEvent event) {
        if(event.getAction() != Action.RIGHT_CLICK_BLOCK || !this.settings.disableBedBombing()) return;
        if(event.getClickedBlock().getType() != Material.BED_BLOCK || event.getPlayer().isOp()) return;
        if(event.getClickedBlock().getWorld().getEnvironment() == Environment.NORMAL) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onWeatherChange(WeatherChangeEvent event) {
        if(event.toWeatherState()) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onHungerChange(FoodLevelChangeEvent event) {
        if(!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        player.setSaturation(1000.0f);
        player.setSaturation(10.0f);
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityTarget(EntityTargetEvent event) {
        if(!(event.getEntity() instanceof Creeper)) return;
        if(!this.settings.disableCreeperPlayerTargeting()) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if(event.getCause() == TeleportCause.ENDER_PEARL) return;

        this.profiles.updateLastLocation(event.getPlayer());
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        if(this.settings.removeStrengthOnEndEnter()
            && event.getTo().getWorld().getEnvironment() == Environment.THE_END) {
            event.getPlayer().removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if(this.settings.disableExplosionsBlockDamage()) {
            event.blockList().clear();
        }

        if(this.claims.isSafezone(event.getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onSignChange(SignChangeEvent event) {
        if(!event.getPlayer().hasPermission(SIGN_COLOR_PERMISSION)) return;
        for(int index = 0; index < 4; index++) {
            event.setLine(index, this.colors.translate(event.getLine(index)));
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        this.profiles.updateDeathStats(player, event.getDeathMessage());

        Player killer = player.getKiller();

        if(killer != null && player != killer && killer.isOnline()) {
            this.profiles.updateKillStats(killer, event.getDeathMessage());
        }

        if(this.settings.lightningEffectOnDeath()) {
            this.runtime.strikeLightningEffect(player, player.getLocation());
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        player.setFireTicks(0);

        Location spawn = this.settings.worldSpawn(Environment.NORMAL);
        event.setRespawnLocation(spawn == null ? player.getWorld().getSpawnLocation() : spawn);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if(this.settings.commandsCooldown() == 0) return;
        if(event.getPlayer().hasPermission(COMMAND_COOLDOWN_BYPASS)) return;

        if(this.timers.isCommandCooldownActive(event.getPlayer())) {
            event.getPlayer().sendMessage(this.messages.commandsCooldown());
            event.setCancelled(true);
            return;
        }

        this.timers.activateCommandCooldown(event.getPlayer(), this.settings.commandsCooldown());
    }

    private void handleKick(DynamicKick event) {
        if(!this.settings.bungeeEnabled() || !this.settings.sendToHubOnKickEnabled()) return;

        event.setCancelled(true);
        event.player().sendMessage(event.kickMessage());

        int randomHub = this.random.nextInt(this.settings.sendToHubOnKickHubs().size());
        String serverName = this.settings.sendToHubOnKickHubs().get(randomHub);
        this.transfer.sendToHub(event.player(), serverName);
    }

    @EventHandler
    public void onFullServerJoin(PlayerLoginEvent event) {
        if(event.getResult() != PlayerLoginEvent.Result.KICK_FULL) return;

        if(!event.getPlayer().hasPermission(JOIN_FULL_SERVER_PERMISSION)) {
            event.disallow(PlayerLoginEvent.Result.KICK_FULL, this.messages.joinFullServerMessage());
            return;
        }

        event.allow();
    }

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if(this.server.isOnline(event.getName())) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                this.messages.playerAlreadyOnline());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);
        Player player = event.getPlayer();

        String rankPrefix = this.chat.rankPrefix(player);

        if(this.settings.joinWelcomeMessageEnabled()) {
            for(String line : this.messages.joinWelcomeMessage()) {
                player.sendMessage(line.replace("<player>", player.getName())
                    .replace("<rankPrefix>", rankPrefix));
            }
        }

        if(this.messages.staffJoinMessage().isEmpty()) return;
        if(!player.hasPermission(STAFF_PERMISSION) || (this.settings.vanishOnJoinEnabled()
            && player.hasPermission(VANISH_ON_JOIN_PERMISSION))) return;

        this.broadcasts.sendStaffMessage(this.messages.staffJoinMessage()
            .replace("<player>", player.getName()));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
        if(this.messages.staffQuitMessage().isEmpty()) return;

        Player player = event.getPlayer();
        if(!event.getPlayer().hasPermission(STAFF_PERMISSION)) return;

        this.broadcasts.sendStaffMessage(this.messages.staffQuitMessage()
            .replace("<player>", player.getName()));
    }
}
