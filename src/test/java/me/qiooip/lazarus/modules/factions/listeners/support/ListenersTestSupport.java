package me.qiooip.lazarus.modules.factions.listeners.support;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.modules.factions.commands.support.CommandsTestSupport;
import me.qiooip.lazarus.modules.factions.listeners.FactionsAbilityHandler;
import me.qiooip.lazarus.modules.factions.listeners.FactionsBlockListener;
import me.qiooip.lazarus.modules.factions.listeners.FactionsEntityListener;
import me.qiooip.lazarus.modules.factions.listeners.FactionsPlayerListener;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsAbilityActivation;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersClaims;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersNms;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersScheduler;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersServer;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersSettings;
import me.qiooip.lazarus.modules.factions.listeners.api.FactionsListenersTimers;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class ListenersTestSupport implements AutoCloseable {

    public final TestBukkitServer bukkit;
    public final CommandsTestSupport.FakeApi api = new CommandsTestSupport.FakeApi();
    public final FakeSettings settings = new FakeSettings();
    public final FakeListenersMessages messages = new FakeListenersMessages();
    public final FakeClaims claims = new FakeClaims();
    public final FakeTimers timers = new FakeTimers();
    public final FakeServer server = new FakeServer();
    public final FakeNms nms = new FakeNms();
    public final FakeScheduler scheduler = new FakeScheduler();
    public final TestActor player = new TestActor("Player", this);

    public ListenersTestSupport() {
        this.bukkit = TestBukkitServer.install();
        this.claims.factionAt = this.playerFaction("Wilderness");
    }

    public ListenersTestSupport withBukkit() {
        return this;
    }

    public FactionsBlockListener blockListener() {
        return new FactionsBlockListener(this.api, this.claims, this.settings, this.messages, this.server,
            this.nms, this.scheduler);
    }

    public FactionsEntityListener entityListener() {
        return new FactionsEntityListener(this.claims, this.settings);
    }

    public FactionsPlayerListener playerListener() {
        return new FactionsPlayerListener(this.api, this.claims, this.settings, this.messages, this.timers,
            this.server);
    }

    public FactionsAbilityHandler abilityHandler() {
        return new FactionsAbilityHandler(this.claims, this.settings, this.messages, this.timers);
    }

    public me.qiooip.lazarus.factions.type.PlayerFaction playerFaction(String name) {
        me.qiooip.lazarus.factions.type.PlayerFaction faction =
            mock(me.qiooip.lazarus.factions.type.PlayerFaction.class);
        when(faction.getId()).thenReturn(UUID.nameUUIDFromBytes(("L:" + name).getBytes()));
        when(faction.getName()).thenReturn(name);
        when(faction.getDisplayName(org.mockito.ArgumentMatchers.any()))
            .thenAnswer(invocation -> name + "-display");
        when(faction.getName(org.mockito.ArgumentMatchers.any())).thenReturn(name);
        when(faction.getDeathbanString()).thenReturn("DB");
        when(faction.getAllies()).thenReturn(new ArrayList<>());
        when(faction.getAlliesAsFactions()).thenReturn(new ArrayList<>());
        when(faction.getOnlinePlayers()).thenReturn(new ArrayList<>());
        when(faction.isSafezone()).thenReturn(false);
        when(faction.areEnderpearlEnabled()).thenReturn(true);
        when(faction.isFriendlyFire()).thenReturn(false);
        return faction;
    }

    public me.qiooip.lazarus.factions.type.SystemFaction systemFaction(String name) {
        me.qiooip.lazarus.factions.type.SystemFaction faction =
            mock(me.qiooip.lazarus.factions.type.SystemFaction.class);
        when(faction.getId()).thenReturn(UUID.nameUUIDFromBytes(("S:" + name).getBytes()));
        when(faction.getName()).thenReturn(name);
        when(faction.getDisplayName(org.mockito.ArgumentMatchers.any()))
            .thenAnswer(invocation -> name + "-display");
        when(faction.getName(org.mockito.ArgumentMatchers.any())).thenReturn(name);
        when(faction.getDeathbanString()).thenReturn("DB");
        when(faction.isSafezone()).thenReturn(false);
        when(faction.areEnderpearlEnabled()).thenReturn(true);
        when(faction.isAbilities()).thenReturn(true);
        return faction;
    }

    public TestActor actor(String name) {
        return new TestActor(name, this);
    }

    public Location location(World world, double x, double y, double z) {
        return new Location(world, x, y, z);
    }

    @Override
    public void close() {
        this.bukkit.close();
    }

    public static final class TestActor {

        public final String name;
        public final UUID uuid;
        public final Player player;
        public final World world;
        public final List<String> messages = new ArrayList<>();
        public final List<String> metadata = new ArrayList<>();
        public Location location;
        public int foodLevel = 20;
        public boolean sneaking;
        public boolean teleportResult = true;
        public final List<Location> teleports = new ArrayList<>();
        public Player killer;

        private TestActor(String name, ListenersTestSupport support) {
            this.name = name;
            this.uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes());
            this.world = mock(World.class);
            when(this.world.getName()).thenReturn("world");
            when(this.world.getEnvironment()).thenReturn(Environment.NORMAL);
            this.location = new Location(this.world, 0D, 64D, 0D);
            this.player = mock(Player.class);
            when(this.player.getUniqueId()).thenReturn(this.uuid);
            when(this.player.getName()).thenReturn(name);
            when(this.player.getWorld()).thenReturn(this.world);
            when(this.player.getLocation()).thenAnswer(invocation -> this.location);
            when(this.player.getFoodLevel()).thenAnswer(invocation -> this.foodLevel);
            when(this.player.isSneaking()).thenAnswer(invocation -> this.sneaking);
            when(this.player.getKiller()).thenAnswer(invocation -> this.killer);
            when(this.player.getGameMode()).thenReturn(org.bukkit.GameMode.SURVIVAL);
            when(this.player.hasPermission(anyString())).thenReturn(false);
            when(this.player.canSee(org.mockito.ArgumentMatchers.any(Player.class))).thenReturn(true);
            when(this.player.teleport(org.mockito.ArgumentMatchers.any(Location.class)))
                .thenAnswer(invocation -> {
                    this.teleports.add(invocation.getArgument(0));
                    return this.teleportResult;
                });
            doAnswer(invocation -> {
                this.messages.add(invocation.getArgument(0));
                return null;
            }).when(this.player).sendMessage(anyString());
            doAnswer(invocation -> {
                this.metadata.add(invocation.getArgument(0));
                return null;
            }).when(this.player).setMetadata(anyString(), org.mockito.ArgumentMatchers.any());
        }
    }

    public static final class FakeSettings implements FactionsListenersSettings {

        public boolean kitmapModeEnabled;
        public int warzoneBreakAfterOverworld;
        public int warzoneBreakAfterNether;
        public boolean factionClaimLiquidFlowFromWildernessToClaims;
        public boolean spawnMobsInWarzone;
        public final Map<Environment, Boolean> abilitiesDenyUsageWorld = new EnumMap<>(Environment.class);
        public final Map<Environment, Boolean> abilitiesDenyUsageDistanceEnabled = new EnumMap<>(Environment.class);
        public final Map<Environment, Integer> abilitiesDenyUsageDistanceBlocks = new EnumMap<>(Environment.class);
        public boolean pvpProtectionCanEnterOwnClaim;
        public boolean factionPlayersTakeOwnDamage;
        public int factionMaxAllies;
        public boolean factionAllyFriendlyFire;
        public String allyColor = "&7";
        public int factionTopKill = 5;

        @Override
        public boolean kitmapModeEnabled() {
            return this.kitmapModeEnabled;
        }

        @Override
        public int warzoneBreakAfterOverworld() {
            return this.warzoneBreakAfterOverworld;
        }

        @Override
        public int warzoneBreakAfterNether() {
            return this.warzoneBreakAfterNether;
        }

        @Override
        public boolean factionClaimLiquidFlowFromWildernessToClaims() {
            return this.factionClaimLiquidFlowFromWildernessToClaims;
        }

        @Override
        public boolean spawnMobsInWarzone() {
            return this.spawnMobsInWarzone;
        }

        @Override
        public boolean abilitiesDenyUsageWorld(Environment environment) {
            return this.abilitiesDenyUsageWorld.getOrDefault(environment, false);
        }

        @Override
        public boolean abilitiesDenyUsageDistanceEnabled(Environment environment) {
            return this.abilitiesDenyUsageDistanceEnabled.getOrDefault(environment, false);
        }

        @Override
        public int abilitiesDenyUsageDistanceBlocks(Environment environment) {
            return this.abilitiesDenyUsageDistanceBlocks.getOrDefault(environment, 0);
        }

        @Override
        public boolean pvpProtectionCanEnterOwnClaim() {
            return this.pvpProtectionCanEnterOwnClaim;
        }

        @Override
        public boolean factionPlayersTakeOwnDamage() {
            return this.factionPlayersTakeOwnDamage;
        }

        @Override
        public int factionMaxAllies() {
            return this.factionMaxAllies;
        }

        @Override
        public boolean factionAllyFriendlyFire() {
            return this.factionAllyFriendlyFire;
        }

        @Override
        public String allyColor() {
            return this.allyColor;
        }

        @Override
        public int factionTopKill() {
            return this.factionTopKill;
        }
    }

    public static final class FakeClaims implements FactionsListenersClaims {

        public Faction factionAt;
        public final Map<Location, Faction> factionAtByLocation = new IdentityHashMap<>();
        public ClaimView claimAt;
        public final Map<Location, ClaimView> claimAtByLocation = new IdentityHashMap<>();
        public Location safeLocation;
        public final Map<ClaimView, Location> safeLocationByClaim = new IdentityHashMap<>();
        public final List<Player> safeLocationPlayers = new ArrayList<>();

        @Override
        public Faction getFactionAt(Location location) {
            if(this.factionAtByLocation.containsKey(location)) {
                return this.factionAtByLocation.get(location);
            }
            return this.factionAt;
        }

        @Override
        public ClaimView getClaimAt(Location location) {
            if(this.claimAtByLocation.containsKey(location)) {
                return this.claimAtByLocation.get(location);
            }
            return this.claimAt;
        }

        @Override
        public Location getSafeLocation(Player player) {
            this.safeLocationPlayers.add(player);
            return this.safeLocation;
        }

        @Override
        public Location getSafeLocation(ClaimView claim) {
            if(this.safeLocationByClaim.containsKey(claim)) {
                return this.safeLocationByClaim.get(claim);
            }
            return this.safeLocation;
        }
    }

    public static final class FakeClaimView implements FactionsListenersClaims.ClaimView {

        public Faction owner;
        public boolean containsResult;
        public int containsCalls;

        @Override
        public Faction getOwner() {
            return this.owner;
        }

        @Override
        public boolean contains(Location location) {
            this.containsCalls++;
            return this.containsResult;
        }
    }

    public static final class FakeTimers implements FactionsListenersTimers {

        public boolean pvpProtectionActive;
        public boolean combatTagActive;
        public boolean homeTimerActive;
        public boolean stuckTimerActive;
        public final List<String> calls = new ArrayList<>();
        public final List<Boolean> pvpPaused = new ArrayList<>();
        public final List<Location> pvpPauseLocations = new ArrayList<>();
        public final List<Player> homeCancelled = new ArrayList<>();
        public final List<Player> stuckCancelled = new ArrayList<>();
        public final List<Player> enderPearlCancelled = new ArrayList<>();

        @Override
        public boolean isPvpProtectionActive(Player player) {
            return this.pvpProtectionActive;
        }

        @Override
        public void pausePvpProtection(Player player, boolean pause, Location location) {
            this.calls.add("pause:" + pause);
            this.pvpPaused.add(pause);
            this.pvpPauseLocations.add(location);
        }

        @Override
        public boolean isCombatTagActive(Player player) {
            return this.combatTagActive;
        }

        @Override
        public boolean isHomeTimerActive(Player player) {
            return this.homeTimerActive;
        }

        @Override
        public void cancelHomeTimer(Player player) {
            this.calls.add("cancelHome");
            this.homeCancelled.add(player);
        }

        @Override
        public boolean isStuckTimerActive(Player player) {
            return this.stuckTimerActive;
        }

        @Override
        public void cancelStuckTimer(Player player) {
            this.calls.add("cancelStuck");
            this.stuckCancelled.add(player);
        }

        @Override
        public void cancelEnderPearlTimer(Player player) {
            this.calls.add("cancelPearl");
            this.enderPearlCancelled.add(player);
        }
    }

    public static final class FakeServer implements FactionsListenersServer {

        public boolean purgeActive;
        public final List<Player> refundMetadata = new ArrayList<>();

        @Override
        public boolean purgeActive() {
            return this.purgeActive;
        }

        @Override
        public void setEnderPearlRefundMetadata(Player player) {
            this.refundMetadata.add(player);
        }
    }

    public static final class FakeNms implements FactionsListenersNms {

        public final Set<Material> kitmapClickables = new HashSet<>();
        public final Set<Material> clickableItems = new HashSet<>();
        public final Set<Material> purgeClickableItems = new HashSet<>();
        public final Set<Material> hoeItems = new HashSet<>();

        @Override
        public Set<Material> kitmapClickables() {
            return this.kitmapClickables;
        }

        @Override
        public Set<Material> clickableItems() {
            return this.clickableItems;
        }

        @Override
        public Set<Material> purgeClickableItems() {
            return this.purgeClickableItems;
        }

        @Override
        public boolean isHoeItem(Material material) {
            return this.hoeItems.contains(material);
        }
    }

    public static final class FakeScheduler implements FactionsListenersScheduler {

        public final List<Runnable> tasks = new ArrayList<>();

        @Override
        public void sync(Runnable task) {
            this.tasks.add(task);
        }

        public void runAll() {
            List<Runnable> copy = new ArrayList<>(this.tasks);
            this.tasks.clear();
            for(Runnable task : copy) task.run();
        }
    }

    public static final class FakeAbilityActivation implements FactionsAbilityActivation {

        private final Player player;
        private final Location location;
        private final boolean projectileAbility;
        public boolean cancelled;
        public int refundCalls;

        public FakeAbilityActivation(Player player, Location location, boolean projectileAbility) {
            this.player = player;
            this.location = location;
            this.projectileAbility = projectileAbility;
        }

        @Override
        public Player getPlayer() {
            return this.player;
        }

        @Override
        public Location getLocation() {
            return this.location;
        }

        @Override
        public boolean isProjectileAbility() {
            return this.projectileAbility;
        }

        @Override
        public void cancel() {
            this.cancelled = true;
        }

        @Override
        public void refundAbilityItem() {
            this.refundCalls++;
        }
    }
}
