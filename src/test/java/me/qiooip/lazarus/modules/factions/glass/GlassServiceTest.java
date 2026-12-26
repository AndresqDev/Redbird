package me.qiooip.lazarus.modules.factions.glass;

import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.type.PlayerFaction;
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
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlassServiceTest {

    private FakeSettings settings;
    private FakeClaims claims;
    private FakeFactions factions;
    private FakeTimers timers;
    private FakeScheduler scheduler;
    private FakeWorld world;
    private FakePlayers players;
    private RecordingListenerRegistrar listeners;
    private GlassService service;
    private World bukkitWorld;
    private Player player;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSettings();
        this.claims = new FakeClaims();
        this.factions = new FakeFactions();
        this.timers = new FakeTimers();
        this.scheduler = new FakeScheduler();
        this.world = new FakeWorld();
        this.players = new FakePlayers();
        this.listeners = new RecordingListenerRegistrar();
        this.service = new GlassService(this.settings, this.claims, this.factions, this.timers,
            this.scheduler, this.world, this.players, this.listeners);
        this.bukkitWorld = mock(World.class);
        when(this.bukkitWorld.getName()).thenReturn("world");
        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getLocation()).thenReturn(new Location(this.bukkitWorld, 0.5D, 64D, 0.5D));
    }

    @Test
    void startSchedulesSetupAndRegistersOuterThenUpdaterListener() {
        this.service.start();

        assertEquals(1, this.scheduler.delayed.size());
        assertEquals(10L, this.scheduler.delay);
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));

        this.scheduler.runDelayed();

        assertEquals(2, this.listeners.registered.size());
        this.service.stop();
        assertEquals(2, this.listeners.unregistered.size());
        this.service.stop();
        assertEquals(2, this.listeners.unregistered.size());
    }

    @Test
    void generateRespectsLoadedChunksAndOverriddenBlocksThenCachesVisual() {
        Location location = new Location(this.bukkitWorld, 1.5D, 64D, 2.5D);
        GlassVisual visual = new GlassVisual(GlassKind.CLAIM_MAP, location, Material.STAINED_GLASS, (byte) 5);
        this.world.chunkLoaded = false;

        this.service.generateGlassVisual(this.player, visual);
        assertNull(this.service.getGlassAt(this.player, location));
        assertTrue(this.world.sent.isEmpty());

        this.world.chunkLoaded = true;
        this.world.blockType = Material.STONE;
        this.service.generateGlassVisual(this.player, visual);
        assertNull(this.service.getGlassAt(this.player, location));
        assertTrue(this.world.sent.isEmpty());

        this.world.blockType = Material.AIR;
        this.service.generateGlassVisual(this.player, visual);
        assertSame(visual, this.service.getGlassAt(this.player, location));
        assertEquals(1, this.world.sent.size());
        assertEquals(Material.STAINED_GLASS, this.world.sent.get(0).material);
        assertEquals((byte) 5, this.world.sent.get(0).data);

        this.service.generateGlassVisual(this.player, visual);
        assertEquals(1, this.world.sent.size());
    }

    @Test
    void clearRestoresLoadedChunksAndDropsUnloadedEntriesWithoutRestore() {
        Location first = new Location(this.bukkitWorld, 1.5D, 64D, 2.5D);
        Location second = new Location(this.bukkitWorld, 3.5D, 64D, 4.5D);
        GlassVisual map = new GlassVisual(GlassKind.CLAIM_MAP, first, Material.STAINED_GLASS, (byte) 14);
        GlassVisual selection = new GlassVisual(GlassKind.CLAIM_SELECTION, second, Material.DIAMOND_BLOCK, (byte) 0);
        this.world.chunkLoaded = true;
        this.world.blockType = Material.AIR;
        this.world.blockData = (byte) 7;
        this.service.generateGlassVisual(this.player, map);
        this.service.generateGlassVisual(this.player, selection);
        assertEquals(2, this.world.sent.size());
        this.world.sent.clear();

        this.service.clearGlassVisuals(this.player, GlassKind.CLAIM_MAP);

        assertNull(this.service.getGlassAt(this.player, first));
        assertNotNull(this.service.getGlassAt(this.player, second));
        assertEquals(1, this.world.sent.size());
        assertEquals(Material.AIR, this.world.sent.get(0).material);
        assertEquals((byte) 7, this.world.sent.get(0).data);

        this.world.chunkLoaded = false;
        this.service.clearGlassVisuals(this.player, GlassKind.CLAIM_SELECTION);
        assertNull(this.service.getGlassAt(this.player, second));
        assertEquals(1, this.world.sent.size());
    }

    @Test
    void clearWithPredicateFiltersMatchingVisuals() {
        Location first = new Location(this.bukkitWorld, 1.5D, 64D, 2.5D);
        Location second = new Location(this.bukkitWorld, 10.5D, 64D, 10.5D);
        GlassVisual near = new GlassVisual(GlassKind.CLAIM_SELECTION, first, Material.DIAMOND_BLOCK, (byte) 0);
        GlassVisual far = new GlassVisual(GlassKind.CLAIM_SELECTION, second, Material.DIAMOND_BLOCK, (byte) 0);
        this.world.chunkLoaded = true;
        this.world.blockType = Material.AIR;
        this.service.generateGlassVisual(this.player, near);
        this.service.generateGlassVisual(this.player, far);
        this.world.sent.clear();

        this.service.clearGlassVisuals(this.player, GlassKind.CLAIM_SELECTION,
            visual -> visual.getLocation().getBlockX() == 1);

        assertNull(this.service.getGlassAt(this.player, first));
        assertNotNull(this.service.getGlassAt(this.player, second));
        assertEquals(1, this.world.sent.size());
    }

    @Test
    void moveWallChecksTimersUsesClaimSidesAndGeneratesWalls() throws Exception {
        this.timers.combat = false;
        this.timers.pvp = true;
        Location to = new Location(this.bukkitWorld, 5.5D, 64D, 5.5D);
        Location from = new Location(this.bukkitWorld, 0.5D, 64D, 0.5D);
        Claim claim = mock(Claim.class);
        PlayerFaction owner = mock(PlayerFaction.class);
        when(owner.isSafezone()).thenReturn(false);
        when(claim.getOwner()).thenReturn(owner);
        when(claim.getClosestSides(to)).thenReturn(Collections.singletonList(new Location(this.bukkitWorld, 5D, 64D, 5D)));
        this.claims.result = new HashSet<>(Collections.singletonList(claim));
        this.world.chunkLoaded = true;
        this.world.blockType = Material.AIR;

        Method method = GlassService.class.getDeclaredMethod("handlePlayerMove", Player.class,
            Location.class, Location.class, GlassKind.class);
        method.setAccessible(true);
        method.invoke(this.service, this.player, from, to, null);

        assertEquals(1, this.timers.combatCalls);
        assertEquals(1, this.timers.pvpCalls);
        assertEquals(8, this.world.sent.size());
        assertEquals(1, this.claims.calls);
        assertEquals(5, this.world.sent.get(0).location.getBlockX());
        assertTrue(this.world.sent.stream().allMatch(sent -> sent.material == Material.STAINED_GLASS));
        assertTrue(this.world.sent.stream().allMatch(sent -> sent.data == 14));
    }

    @Test
    void moveWallSkipsWhenNoTimerActiveAndRemovesSafezoneFromSpawnWall() throws Exception {
        this.timers.combat = false;
        this.timers.pvp = false;
        Location to = new Location(this.bukkitWorld, 5.5D, 64D, 5.5D);
        Method method = GlassService.class.getDeclaredMethod("handlePlayerMove", Player.class,
            Location.class, Location.class, GlassKind.class);
        method.setAccessible(true);
        method.invoke(this.service, this.player, null, to, null);
        assertEquals(0, this.claims.calls);

        this.timers.combat = true;
        this.timers.combatCalls = 0;
        this.timers.pvpCalls = 0;
        Claim claim = mock(Claim.class);
        PlayerFaction owner = mock(PlayerFaction.class);
        when(owner.isSafezone()).thenReturn(false);
        when(claim.getOwner()).thenReturn(owner);
        this.claims.result = new HashSet<>(Collections.singletonList(claim));
        method.invoke(this.service, this.player, null, to, null);
        assertEquals(1, this.timers.combatCalls);
        assertEquals(0, this.timers.pvpCalls);
        assertTrue(this.world.sent.isEmpty());
    }

    private static final class FakeSettings implements GlassSettings {

        private boolean canEnterOwnClaim;

        @Override
        public boolean canEnterOwnClaim() {
            return this.canEnterOwnClaim;
        }
    }

    private static final class FakeClaims implements GlassClaims {

        private Set<Claim> result = new HashSet<>();
        private int calls;

        @Override
        public Set<Claim> getClaimsInSelection(World world, int x1, int x2, int z1, int z2) {
            this.calls++;
            return this.result;
        }
    }

    private static final class FakeFactions implements GlassFactions {

        private PlayerFaction playerFaction;

        @Override
        public PlayerFaction getPlayerFaction(Player player) {
            return this.playerFaction;
        }
    }

    private static final class FakeTimers implements GlassTimers {

        private boolean combat;
        private boolean pvp;
        private int combatCalls;
        private int pvpCalls;

        @Override
        public boolean isCombatTagActive(Player player) {
            this.combatCalls++;
            return this.combat;
        }

        @Override
        public boolean isPvpProtActive(Player player) {
            this.pvpCalls++;
            return this.pvp;
        }
    }

    private static final class FakeScheduler implements GlassScheduler {

        private final List<Runnable> delayed = new ArrayList<>();
        private long delay;
        private ThreadFactory threadFactory;

        @Override
        public void syncLater(Runnable runnable, long delay) {
            this.delayed.add(runnable);
            this.delay = delay;
        }

        @Override
        public ThreadFactory newThreadFactory(String nameFormat) {
            this.threadFactory = runnable -> {
                Thread thread = new Thread(runnable, nameFormat.replace("%d", "1"));
                thread.setDaemon(true);
                return thread;
            };
            return this.threadFactory;
        }

        private void runDelayed() {
            while(!this.delayed.isEmpty()) {
                this.delayed.remove(0).run();
            }
        }
    }

    private static final class FakeWorld implements GlassWorld {

        private boolean chunkLoaded;
        private Material blockType;
        private byte blockData;
        private final List<Sent> sent = new ArrayList<>();

        @Override
        public boolean isChunkLoaded(Location location) {
            return this.chunkLoaded;
        }

        @Override
        public void getChunkAtAsync(Location location, Runnable callback) {
            callback.run();
        }

        @Override
        public Material blockType(Location location) {
            return this.blockType;
        }

        @Override
        public byte blockData(Location location) {
            return this.blockData;
        }

        @Override
        public void sendBlockChange(Player player, Location location, Material material, byte data) {
            this.sent.add(new Sent(location.clone(), material, data));
        }
    }

    private static final class Sent {

        private final Location location;
        private final Material material;
        private final byte data;

        private Sent(Location location, Material material, byte data) {
            this.location = location;
            this.material = material;
            this.data = data;
        }
    }

    private static final class FakePlayers implements GlassPlayers {

        private final List<Player> online = new ArrayList<>();

        @Override
        public Collection<? extends Player> getOnlinePlayers() {
            return this.online;
        }
    }

    private static final class RecordingListenerRegistrar implements ListenerRegistrar {

        private final List<Listener> registered = new ArrayList<>();
        private final List<Listener> unregistered = new ArrayList<>();

        @Override
        public void register(Listener listener) {
            this.registered.add(listener);
        }

        @Override
        public void unregister(Listener listener) {
            this.unregistered.add(listener);
        }
    }
}
