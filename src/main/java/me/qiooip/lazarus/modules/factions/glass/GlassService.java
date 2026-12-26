package me.qiooip.lazarus.modules.factions.glass;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.modules.factions.api.GlassApi;
import me.qiooip.lazarus.modules.factions.api.GlassClaims;
import me.qiooip.lazarus.modules.factions.api.GlassFactions;
import me.qiooip.lazarus.modules.factions.api.GlassKind;
import me.qiooip.lazarus.modules.factions.api.GlassPlayers;
import me.qiooip.lazarus.modules.factions.api.GlassScheduler;
import me.qiooip.lazarus.modules.factions.api.GlassSettings;
import me.qiooip.lazarus.modules.factions.api.GlassTimers;
import me.qiooip.lazarus.modules.factions.api.GlassVisual;
import me.qiooip.lazarus.modules.factions.api.GlassWorld;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

public final class GlassService implements GlassApi, Listener {

    private static final int WALL_BORDER_HEIGHT = 4;
    private static final int WALL_BORDER_WIDTH = 5;

    private final GlassSettings settings;
    private final GlassClaims claims;
    private final GlassFactions factions;
    private final GlassTimers timers;
    private final GlassScheduler scheduler;
    private final GlassWorld world;
    private final GlassPlayers players;
    private final ListenerRegistrar listenerRegistrar;

    private final Map<UUID, Map<Location, GlassVisual>> glassCache;
    private final Set<Material> overriddenBlocks;

    private ScheduledThreadPoolExecutor executor;
    private ScheduledFuture<?> updater;
    private GlassUpdater glassUpdater;
    private boolean started;
    private boolean stopped;
    private boolean listenerRegistered;
    private boolean updaterRegistered;

    public GlassService(
        GlassSettings settings,
        GlassClaims claims,
        GlassFactions factions,
        GlassTimers timers,
        GlassScheduler scheduler,
        GlassWorld world,
        GlassPlayers players,
        ListenerRegistrar listenerRegistrar
    ) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.claims = Objects.requireNonNull(claims, "claims");
        this.factions = Objects.requireNonNull(factions, "factions");
        this.timers = Objects.requireNonNull(timers, "timers");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.world = Objects.requireNonNull(world, "world");
        this.players = Objects.requireNonNull(players, "players");
        this.listenerRegistrar = Objects.requireNonNull(listenerRegistrar, "listenerRegistrar");
        this.glassCache = new ConcurrentHashMap<>();
        this.overriddenBlocks = EnumSet.of(Material.AIR, Material.LONG_GRASS, Material.DOUBLE_PLANT,
            Material.YELLOW_FLOWER, Material.RED_ROSE, Material.VINE);
    }

    public void start() {
        if(this.started) return;
        this.scheduler.syncLater(this::setupTasks, 10L);
        this.listenerRegistrar.register(this);
        this.listenerRegistered = true;
        this.started = true;
        this.stopped = false;
    }

    public void stop() {
        if(this.stopped) return;
        this.stopped = true;
        this.disable();
        if(this.updaterRegistered && this.glassUpdater != null) {
            this.listenerRegistrar.unregister(this.glassUpdater);
            this.updaterRegistered = false;
        }
        if(this.listenerRegistered) {
            this.listenerRegistrar.unregister(this);
            this.listenerRegistered = false;
        }
        this.started = false;
    }

    private void setupTasks() {
        this.executor = new ScheduledThreadPoolExecutor(2, this.scheduler.newThreadFactory("Glass Thread - %d"));
        this.executor.setRemoveOnCancelPolicy(true);

        this.glassUpdater = new GlassUpdater();
        this.updaterRegistered = true;
        this.updater = this.executor.scheduleAtFixedRate(this.glassUpdater, 0L, 100L, TimeUnit.MILLISECONDS);
    }

    @Override
    public void disable() {
        this.glassCache.clear();

        if(this.updater != null) this.updater.cancel(true);
        if(this.executor != null) this.executor.shutdownNow();
    }

    private void addGlassInfo(Player player, GlassVisual visual) {
        this.glassCache.computeIfAbsent(player.getUniqueId(),
            key -> new ConcurrentHashMap<>()).put(visual.getLocation(), visual);
    }

    private void clearGlassInfoForPlayer(Player player) {
        this.glassCache.remove(player.getUniqueId());
    }

    private Map<Location, GlassVisual> getGlassInfoForPlayer(Player player) {
        return this.glassCache.get(player.getUniqueId());
    }

    @Override
    public GlassVisual getGlassAt(Player player, Location location) {
        Map<Location, GlassVisual> glassInfo = this.glassCache.get(player.getUniqueId());
        return glassInfo != null ? glassInfo.get(location) : null;
    }

    @Override
    public void generateGlassVisual(Player player, GlassVisual visual) {
        if(this.getGlassAt(player, visual.getLocation()) != null) return;

        Location location = visual.getLocation();
        if(!this.world.isChunkLoaded(location)) return;

        this.world.getChunkAtAsync(location, () -> {
            Material material = this.world.blockType(location);
            if(!this.overriddenBlocks.contains(material)) return;

            this.world.sendBlockChange(player, location, visual.getMaterial(), visual.getData());
            this.addGlassInfo(player, visual);
        });
    }

    @Override
    public void clearGlassVisuals(Player player, GlassKind type) {
        this.clearGlassVisuals(player, visual -> visual.getKind() == type);
    }

    @Override
    public void clearGlassVisuals(Player player, GlassKind type, Predicate<GlassVisual> predicate) {
        this.clearGlassVisuals(player, visual -> visual.getKind() == type && predicate.test(visual));
    }

    private void clearGlassVisuals(Player player, Predicate<GlassVisual> predicate) {
        Map<Location, GlassVisual> glassInfo = this.getGlassInfoForPlayer(player);
        if(glassInfo == null) return;

        Iterator<Entry<Location, GlassVisual>> iterator = glassInfo.entrySet().iterator();

        while(iterator.hasNext()) {
            Entry<Location, GlassVisual> entry = iterator.next();
            if(!predicate.test(entry.getValue())) continue;

            Location location = entry.getKey();

            if(!this.world.isChunkLoaded(location)) {
                iterator.remove();
                continue;
            }

            this.world.sendBlockChange(player, entry.getKey(), this.world.blockType(location), this.world.blockData(location));
            iterator.remove();
        }
    }

    @Override
    public void clearGlassInfo(Player player) {
        this.clearGlassInfoForPlayer(player);
    }

    private GlassKind getGlassType(Player player, GlassKind forced) {
        if(forced != null) {
            return forced;
        } else if(this.timers.isCombatTagActive(player)) {
            return GlassKind.SPAWN_WALL;
        } else if(this.timers.isPvpProtActive(player)) {
            return GlassKind.CLAIM_WALL;
        } else {
            return null;
        }
    }

    private void handlePlayerMove(Player player, Location from, Location to) {
        this.handlePlayerMove(player, from, to, null);
    }

    private void handlePlayerMove(Player player, Location from, Location to, GlassKind forced) {
        GlassKind type = this.getGlassType(player, forced);
        if(type == null) return;

        this.clearGlassVisuals(player, type, visual -> {
            Location loc = visual.getLocation();

            return loc.getWorld().getName().equals(to.getWorld().getName())
                && (Math.abs(loc.getBlockX() - to.getBlockX()) > WALL_BORDER_WIDTH
                || Math.abs(loc.getBlockY() - to.getBlockY()) > WALL_BORDER_HEIGHT
                || Math.abs(loc.getBlockZ() - to.getBlockZ()) > WALL_BORDER_WIDTH);
        });

        Set<Claim> claims = this.claims.getClaimsInSelection(to.getWorld(),
            to.getBlockX() - WALL_BORDER_WIDTH, to.getBlockX() + WALL_BORDER_WIDTH,
            to.getBlockZ() - WALL_BORDER_WIDTH, to.getBlockZ() + WALL_BORDER_WIDTH);

        if(claims.isEmpty()) return;

        if(type == GlassKind.SPAWN_WALL) {
            claims.removeIf(claim -> !claim.getOwner().isSafezone());
        } else {
            PlayerFaction playerFaction = this.factions.getPlayerFaction(player);

            claims.removeIf(claim -> claim.getOwner() instanceof RoadFaction || claim.getOwner().isSafezone()
                || (this.settings.canEnterOwnClaim() && claim.getOwner() == playerFaction));
        }

        claims.forEach(claim -> claim.getClosestSides(to).forEach(side -> {
            for(int y = -WALL_BORDER_HEIGHT + 1; y <= WALL_BORDER_HEIGHT; y++) {
                Location location = side.clone();
                location.setY(to.getBlockY() + y);

                this.generateGlassVisual(player, new GlassVisual(type, location,
                    Material.STAINED_GLASS, (byte) 14));
            }
        }));
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.clearGlassInfoForPlayer(event.getPlayer());
    }

    private final class GlassUpdater implements Runnable, Listener {

        private final Map<UUID, Location> lastPlayerLocations;

        private GlassUpdater() {
            this.lastPlayerLocations = new HashMap<>();
            GlassService.this.listenerRegistrar.register(this);
        }

        public boolean isEqual(Location loc1, Location loc2) {
            return loc1.getWorld() == loc2.getWorld()
                && loc1.getBlockX() == loc2.getBlockX()
                && loc1.getBlockY() == loc2.getBlockY()
                && loc1.getBlockZ() == loc2.getBlockZ();
        }

        @EventHandler
        public void onPlayerQuit(PlayerQuitEvent event) {
            this.lastPlayerLocations.remove(event.getPlayer().getUniqueId());
        }

        @Override
        public void run() {
            try {
                for(Player player : GlassService.this.players.getOnlinePlayers()) {
                    Location lastLocation = this.lastPlayerLocations.get(player.getUniqueId());

                    if(lastLocation == null || !this.isEqual(lastLocation, player.getLocation())) {
                        GlassService.this.handlePlayerMove(player, lastLocation, player.getLocation());
                        this.lastPlayerLocations.put(player.getUniqueId(), player.getLocation());
                    }
                }
            } catch(Throwable throwable) {
                throwable.printStackTrace();
            }
        }
    }
}
