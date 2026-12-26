package me.qiooip.lazarus.modules.factions.claims;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.Claim;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.factions.type.RoadFaction;
import me.qiooip.lazarus.factions.type.SpawnFaction;
import me.qiooip.lazarus.modules.factions.api.ClaimsEconomy;
import me.qiooip.lazarus.modules.factions.api.ClaimsFactions;
import me.qiooip.lazarus.modules.factions.api.ClaimsGlass;
import me.qiooip.lazarus.modules.factions.api.ClaimsLoadResult;
import me.qiooip.lazarus.modules.factions.api.ClaimsMessages;
import me.qiooip.lazarus.modules.factions.api.ClaimsScheduler;
import me.qiooip.lazarus.modules.factions.api.ClaimsSelection;
import me.qiooip.lazarus.modules.factions.api.ClaimsServer;
import me.qiooip.lazarus.modules.factions.api.ClaimsSettings;
import me.qiooip.lazarus.modules.factions.api.ClaimsStorage;
import me.qiooip.lazarus.modules.factions.api.FactionsLog;
import me.qiooip.lazarus.modules.factions.api.TerritoryFormat;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.modules.factions.support.TestPlayer;
import me.qiooip.lazarus.platform.bukkit.events.ListenerRegistrar;
import me.qiooip.lazarus.selection.Selection;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockingDetails;
import static org.mockito.Mockito.when;

class ClaimsServiceTest {

    private TestBukkitServer bukkit;
    private FactionsManager previousFactions;
    private FactionsManager factionsManager;
    private FakeStorage storage;
    private FakeSettings settings;
    private FakeMessages messages;
    private FakeFactions factions;
    private FakeSelection selection;
    private FakeGlass glass;
    private FakeEconomy economy;
    private FakeServer server;
    private FakeFormat format;
    private FakeScheduler scheduler;
    private FakeLog log;
    private RecordingListenerRegistrar listeners;
    private ClaimsService service;
    private World world;
    private PlayerFaction team;

    @BeforeEach
    void setUp() throws Exception {
        this.bukkit = TestBukkitServer.install();
        this.replaceFactionsManager(mock(FactionsManager.class));
        this.storage = new FakeStorage();
        this.settings = new FakeSettings();
        this.messages = new FakeMessages();
        this.factions = new FakeFactions();
        this.selection = new FakeSelection();
        this.glass = new FakeGlass();
        this.economy = new FakeEconomy();
        this.server = new FakeServer();
        this.format = new FakeFormat();
        this.scheduler = new FakeScheduler();
        this.log = new FakeLog();
        this.listeners = new RecordingListenerRegistrar();
        this.service = this.newService();
        this.world = mock(World.class);
        when(this.world.getName()).thenReturn("world");
        when(this.world.getEnvironment()).thenReturn(World.Environment.NORMAL);
        when(this.bukkit.server().getWorld("world")).thenReturn(this.world);
        this.team = new PlayerFaction("Team");
        this.team.setDtrOnLoad(1.1D);
        this.team.setAllies(new ArrayList<>());
        when(this.factionsManager.getFactionByUuid(this.team.getId())).thenReturn(this.team);
    }

    @AfterEach
    void tearDown() throws Exception {
        this.restoreFactionsManager();
        this.bukkit.close();
    }

    private ClaimsService newService() {
        return new ClaimsService(this.storage, this.settings, this.messages, this.factions,
            this.selection, this.glass, this.economy, this.server, this.format, this.scheduler,
            this.log, this.listeners);
    }

    private void replaceFactionsManager(FactionsManager manager) throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        if(this.previousFactions == null) {
            this.previousFactions = (FactionsManager) field.get(null);
        }
        this.factionsManager = manager;
        field.set(null, manager);
    }

    private void restoreFactionsManager() throws Exception {
        Field field = FactionsManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        field.set(null, this.previousFactions);
    }

    @Test
    void loadRetainsOrphansForJsonAndFiltersThemForMongo() {
        Claim valid = this.claim(this.team, 10, 15, 10, 15);
        Claim orphan = this.claim(this.team, 30, 35, 30, 35);
        orphan.setOwnerId(UUID.randomUUID());
        this.storage.result = new ClaimsLoadResult(Arrays.asList(valid, orphan), true, true);

        this.service.start();

        assertEquals(2, this.service.getClaims().size());
        assertSame(valid, this.claimAt(10, 10));
        assertNull(this.claimAt(30, 30));
        assertEquals(Collections.singletonList(valid), this.team.getClaims());
        assertEquals(Collections.singletonList("- &7Loaded &a2 &7claims."), this.log.messages);
        assertEquals(1, this.listeners.registered.size());
        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void loadWithoutFileContentSkipsLogAndRetainsEmptyList() {
        this.storage.result = new ClaimsLoadResult(Collections.emptyList(), false, true);

        this.service.start();

        assertTrue(this.service.getClaims().isEmpty());
        assertTrue(this.log.messages.isEmpty());
    }

    @Test
    void loadTruncatesMongoToResolvedOwnersAndLogsFilteredCount() {
        Claim valid = this.claim(this.team, 10, 15, 10, 15);
        Claim orphan = this.claim(this.team, 30, 35, 30, 35);
        orphan.setOwnerId(UUID.randomUUID());
        this.storage.result = new ClaimsLoadResult(Arrays.asList(orphan, valid), true, false);

        this.service.start();

        assertEquals(Collections.singletonList(valid), this.service.getClaims());
        assertEquals(Collections.singletonList(valid), this.team.getClaims());
        assertEquals(Collections.singletonList("- &7Loaded &a1 &7claims."), this.log.messages);
    }

    @Test
    void factionAtPrefersClaimThenAppliesWarzoneRadius() {
        Claim claim = this.claim(this.team, 0, 15, 0, 15);
        this.storage.result = new ClaimsLoadResult(Collections.singletonList(claim), true, true);
        this.settings.warzoneRadius = 8;
        this.service.start();

        assertSame(this.team, this.factionAt(0, 0));
        assertSame(this.service.getWarzone(), this.factionAt(8, -8));
        assertSame(this.service.getWilderness(), this.factionAt(16, 0));
        assertSame(this.service.getWilderness(), this.factionAt(0, 16));
        assertSame(claim, this.service.getClaimAt(new Location(this.world, 3.5D, 200D, 4.5D)));
    }

    @Test
    void priceTruncatesAndUsesDifferenceSizes() {
        this.service.start();

        assertEquals(112, this.service.getClaimPrice(this.team, 225));
        assertEquals(12, this.service.getClaimPrice(this.team, 25));
        assertEquals(0, this.service.getClaimPrice(this.team, 1));
        this.settings.price = 0.75D;
        assertEquals(18, this.service.getClaimPrice(this.team, 25));
    }

    @Test
    void addRemoveAndOverlapCacheFollowLegacyLastWriteAndUncacheQuirks() {
        this.service.start();
        Claim first = this.claim(this.team, 10, 15, 10, 15);
        Claim second = this.claim(this.team, 12, 17, 12, 17);

        assertTrue(this.service.addClaim(first));
        assertTrue(this.service.addClaim(second));
        assertSame(second, this.claimAt(14, 14));
        assertSame(first, this.claimAt(10, 10));

        assertTrue(this.service.removeClaim(first));

        assertNull(this.claimAt(14, 14));
        assertSame(second, this.claimAt(17, 17));
        assertEquals(Collections.singletonList(second), this.service.getClaims());
        assertEquals(Collections.singletonList(second), this.team.getClaims());
    }

    @Test
    void cancelledEventsBlockAddRemoveAndUnclaimAllButNotDisband() {
        Claim first = this.claim(this.team, 10, 15, 10, 15);
        Claim second = this.claim(this.team, 20, 25, 20, 25);
        this.storage.result = new ClaimsLoadResult(Collections.singletonList(first), true, true);
        this.service.start();
        this.bukkit.beforeDispatch = event -> {
            if(event instanceof FactionClaimChangeEvent) {
                ((FactionClaimChangeEvent) event).setCancelled(true);
            }
        };

        assertFalse(this.service.addClaim(second));
        assertFalse(this.service.removeClaim(first));
        assertFalse(this.service.removeAllClaims(this.team, ClaimChangeReason.UNCLAIM_ALL));
        assertEquals(Collections.singletonList(first), this.service.getClaims());
        assertSame(first, this.claimAt(10, 10));

        assertTrue(this.service.removeAllClaims(this.team, ClaimChangeReason.DISBAND));
        assertTrue(this.service.getClaims().isEmpty());
        assertTrue(this.team.getClaims().isEmpty());
        assertNull(this.claimAt(10, 10));
    }

    @Test
    void removeAllClaimsReturnsTrueForEmptyWithoutEvent() {
        this.service.start();
        int events = this.bukkit.events().size();

        assertTrue(this.service.removeAllClaims(this.team, ClaimChangeReason.UNCLAIM_ALL));
        assertEquals(events, this.bukkit.events().size());
    }

    @Test
    void deleteAllPlayerFactionClaimsKeepsSystemClaimsAndLeavesFactionListDangling() {
        SpawnFaction spawn = new SpawnFaction();
        Claim system = this.claim(spawn, 0, 15, 0, 15);
        Claim faction = this.claim(this.team, 100, 120, 100, 120);
        Claim orphan = this.claim(this.team, 200, 220, 200, 220);
        orphan.setOwnerId(UUID.randomUUID());
        when(this.factionsManager.getFactionByUuid(spawn.getId())).thenReturn(spawn);
        when(this.factionsManager.getFactionByUuid(orphan.getOwnerId())).thenReturn(null);
        this.storage.result = new ClaimsLoadResult(Arrays.asList(system, faction, orphan), true, true);
        this.service.start();
        this.storage.writes.clear();
        this.log.messages.clear();

        this.service.deleteAllPlayerFactionClaims();

        assertEquals(Collections.singletonList(system), this.service.getClaims());
        assertSame(system, this.claimAt(0, 0));
        assertNull(this.claimAt(100, 100));
        assertNull(this.claimAt(200, 200));
        assertEquals(Collections.singletonList(faction), this.team.getClaims());
        assertEquals(1, this.storage.deleteAllCalls);
        assertEquals(1, this.storage.writes.size());
        assertEquals(Collections.singletonList(system), this.storage.writes.get(0));
        assertEquals(Collections.singletonList("- &cDeleted &e2 &cplayer faction claims."), this.log.messages);
    }

    @Test
    void selectionSamplingMissesSmallUnalignedClaims() {
        Claim small = this.claim(this.team, 111, 112, 111, 112);
        this.storage.result = new ClaimsLoadResult(Collections.singletonList(small), true, true);
        this.service.start();

        assertSame(small, this.claimAt(111, 111));
        assertTrue(this.service.getClaimsInSelection(this.world, 110, 114, 110, 114).isEmpty());
        assertTrue(this.service.getClaimsInSelection(this.world, 111, 112, 111, 112).contains(small));
    }

    @Test
    void connectedSelectionChecksExpandedExistingCornersAndMidpoints() {
        Claim existing = this.claim(this.team, 100, 120, 100, 120);
        this.team.addClaim(existing);
        this.service.start();

        assertTrue(this.service.isSelectionConnected(this.team, this.claim(this.team, 121, 126, 100, 105)));
        assertTrue(this.service.isSelectionConnected(this.team, this.claim(this.team, 100, 105, 121, 126)));
        assertFalse(this.service.isSelectionConnected(this.team, this.claim(this.team, 200, 205, 200, 205)));
        this.settings.mustConnect = false;
        assertTrue(this.service.isSelectionConnected(this.team, this.claim(this.team, 200, 205, 200, 205)));
    }

    @Test
    void canClaimSelectionChecksWarzoneOverlapBufferAndRoads() {
        Claim existing = this.claim(this.team, 100, 120, 100, 120);
        RoadFaction road = new RoadFaction("NorthRoad");
        Claim roadClaim = this.claim(road, 300, 305, 303, 308);
        when(this.factionsManager.getFactionByUuid(road.getId())).thenReturn(road);
        this.storage.result = new ClaimsLoadResult(Arrays.asList(existing, roadClaim), true, true);
        this.service.start();
        Player player = mock(Player.class);

        this.settings.warzoneRadius = 8;
        assertFalse(this.service.canClaimSelection(this.team, this.claim(this.team, 5, 10, 5, 10), player, false));
        assertTrue(this.messagesSent(player).isEmpty());
        assertFalse(this.service.canClaimSelection(this.team, this.claim(this.team, 5, 10, 5, 10), player, true));
        assertEquals(Collections.singletonList("P|cannot-warzone"), this.messagesSent(player));

        this.settings.warzoneRadius = 1;
        org.mockito.Mockito.clearInvocations(player);
        assertFalse(this.service.canClaimSelection(this.team, this.claim(this.team, 100, 105, 100, 105), player, false));
        assertTrue(this.messagesSent(player).contains("P|overlapping"));

        org.mockito.Mockito.clearInvocations(player);
        assertTrue(this.service.canClaimSelection(this.team, this.claim(this.team, 122, 127, 100, 105), player, false));
        assertTrue(this.messagesSent(player).isEmpty());

        org.mockito.Mockito.clearInvocations(player);
        this.settings.ignoreRoads = true;
        assertTrue(this.service.canClaimSelection(this.team, this.claim(this.team, 307, 312, 300, 305), player, false));
        this.settings.ignoreRoads = false;
        org.mockito.Mockito.clearInvocations(player);
        assertFalse(this.service.canClaimSelection(this.team, this.claim(this.team, 307, 312, 300, 305), player, false));
        assertEquals(Collections.singletonList("P|buffer-2"), this.messagesSent(player));
    }

    @Test
    void safeLocationsLoopAndUseSideAccordingToMaximumSign() {
        Claim positive = this.claim(this.team, 100, 120, 100, 120);
        PlayerFaction negativeTeam = new PlayerFaction("Negative");
        Claim negative = this.claim(negativeTeam, -30, -20, -40, -30);
        when(this.factionsManager.getFactionByUuid(negativeTeam.getId())).thenReturn(negativeTeam);
        when(this.world.getHighestBlockYAt(122, 122)).thenReturn(70);
        when(this.world.getHighestBlockYAt(-32, -42)).thenReturn(80);
        when(this.world.getHighestBlockYAt(201, 201)).thenReturn(66);
        this.storage.result = new ClaimsLoadResult(Arrays.asList(positive, negative), true, true);
        this.service.start();

        Location safe = this.service.getSafeLocation(positive);
        assertEquals(122D, safe.getX());
        assertEquals(70D, safe.getY());
        assertEquals(122D, safe.getZ());
        Location negativeSafe = this.service.getSafeLocation(negative);
        assertEquals(-32D, negativeSafe.getX());
        assertEquals(80D, negativeSafe.getY());
        assertEquals(-42D, negativeSafe.getZ());

        Player player = mock(Player.class);
        when(player.getWorld()).thenReturn(this.world);
        when(player.getLocation()).thenReturn(new Location(this.world, 200.5D, 64D, 200.5D));
        Location wildernessSafe = this.service.getSafeLocation(player);
        assertEquals(201.5D, wildernessSafe.getX());
        assertEquals(66D, wildernessSafe.getY());
        assertEquals(201.5D, wildernessSafe.getZ());
    }

    @Test
    void refundsAddBalanceAsyncAndPreserveDisbandEconomyBranchAndLeaderNpe() {
        this.team.setBalance(0);
        TestPlayer leader = new TestPlayer("Leader");
        this.bukkit.registerOnline(leader);
        FactionPlayer member = new FactionPlayer(leader.getUniqueId(), this.team);
        member.setRole(Role.LEADER);
        this.team.addMember(member);
        Claim claim = this.claim(this.team, 100, 120, 100, 120);
        this.service.start();
        this.team.addClaim(claim);

        FactionClaimChangeEvent unclaim = new FactionClaimChangeEvent(this.team,
            Collections.singletonList(claim), ClaimChangeReason.UNCLAIM);
        this.service.onFactionClaimChange(unclaim);
        assertEquals(1, this.scheduler.tasks.size());
        this.scheduler.runAll();

        assertEquals(100, this.team.getBalance());
        assertEquals(Collections.singletonList("P|unclaim-refund-100"), leader.messages());

        OfflinePlayer offline = mock(OfflinePlayer.class);
        this.server.players.put(leader.getUniqueId(), offline);
        FactionClaimChangeEvent disband = new FactionClaimChangeEvent(this.team,
            Collections.singletonList(claim), ClaimChangeReason.DISBAND);
        this.service.onFactionClaimChange(disband);
        this.scheduler.runAll();

        assertEquals(1, this.economy.balances.size());
        assertEquals(offline, this.economy.balances.get(0).getKey());
        assertEquals(100, this.economy.balances.get(0).getValue());

        PlayerFaction leaderless = new PlayerFaction("Leaderless");
        FactionClaimChangeEvent leaderlessEvent = new FactionClaimChangeEvent(leaderless,
            Collections.singletonList(this.claim(leaderless, 0, 5, 0, 5)), ClaimChangeReason.DISBAND);
        this.service.onFactionClaimChange(leaderlessEvent);
        assertThrows(NullPointerException.class, () -> this.scheduler.tasks.get(this.scheduler.tasks.size() - 1).run());
    }

    @Test
    void storageRemoveHookSchedulesDeletionAtExecutionTime() {
        this.service.start();
        Claim claim = this.claim(this.team, 100, 120, 100, 120);
        List<Claim> live = new ArrayList<>(Collections.singletonList(claim));
        FactionClaimChangeEvent event = new FactionClaimChangeEvent(this.team, live, ClaimChangeReason.UNCLAIM_ALL);
        live.clear();

        this.service.onClaimRemove(event);

        assertEquals(1, this.storage.removeEvents.size());
        assertSame(event, this.storage.removeEvents.get(0));
    }

    @Test
    void interactionRejectsUnsetSelectionAndClearsOnRightClickAir() {
        this.service.start();
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("Player");
        when(this.factionsManager.getPlayerFaction(player)).thenReturn(this.team);
        this.factions.factions.put(player, this.team);
        Location clicked = new Location(this.world, 100.5D, 64D, 100.5D);
        Block block = mock(Block.class);
        when(block.getLocation()).thenReturn(clicked);
        org.bukkit.inventory.ItemStack wand = mock(org.bukkit.inventory.ItemStack.class);
        Selection wandSelection = new Selection(player, me.qiooip.lazarus.selection.SelectionType.CLAIM, null, wand);
        this.selection.selections.put(player, wandSelection);
        when(player.isSneaking()).thenReturn(true);
        when(player.getItemInHand()).thenReturn(wand);
        PlayerInteractEvent shiftClick = new PlayerInteractEvent(player,
            org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, wand, block, BlockFace.UP);

        this.service.onPlayerInteract(shiftClick);

        assertTrue(this.messagesSent(player).contains("P|selection-not-set"));
        assertTrue(this.selection.removed.isEmpty());

        PlayerInteractEvent rightClickAir = new PlayerInteractEvent(player,
            org.bukkit.event.block.Action.RIGHT_CLICK_AIR, wand, null, null);

        this.service.onPlayerInteract(rightClickAir);

        assertTrue(this.messagesSent(player).contains("P|selection-cleared"));
        assertNull(wandSelection.getPosOne());
        assertNull(wandSelection.getPosTwo());
        assertEquals(1, this.scheduler.tasks.size());
        this.scheduler.runAll();
        assertEquals(Collections.singletonList(player), this.glass.clearedSelection);
    }

    @Test
    void interactionPurchasesClaimWhenShiftClicking() {
        when(this.world.getHighestBlockYAt(anyInt(), anyInt())).thenReturn(64);
        this.service.start();
        this.team.setBalance(100);
        TestPlayer leader = new TestPlayer("Leader");
        leader.location(new Location(this.world, 100.5D, 64D, 100.5D));
        this.bukkit.registerOnline(leader);
        FactionPlayer member = new FactionPlayer(leader.getUniqueId(), this.team);
        member.setRole(Role.LEADER);
        this.team.addMember(member);
        Player player = leader.asPlayer();
        when(player.isSneaking()).thenReturn(true);
        when(this.factionsManager.getPlayerFaction(player)).thenReturn(this.team);
        this.factions.factions.put(player, this.team);
        org.bukkit.inventory.ItemStack wand = mock(org.bukkit.inventory.ItemStack.class);
        Selection wandSelection = new Selection(player, me.qiooip.lazarus.selection.SelectionType.CLAIM, null, wand);
        wandSelection.setPosOne(new Location(this.world, 100.5D, 64D, 100.5D));
        wandSelection.setPosTwo(new Location(this.world, 105.5D, 64D, 105.5D));
        this.selection.selections.put(player, wandSelection);
        when(player.getItemInHand()).thenReturn(wand);
        PlayerInteractEvent event = new PlayerInteractEvent(player,
            org.bukkit.event.block.Action.LEFT_CLICK_BLOCK, wand, mock(Block.class), BlockFace.UP);

        this.service.onPlayerInteract(event);

        assertEquals(1, this.service.getClaims().size());
        assertSame(this.team, this.service.getClaims().get(0).getOwner());
        assertEquals(88, this.team.getBalance());
        assertEquals(Collections.singletonList(player), this.selection.removed);
        assertTrue(leader.messages().stream().anyMatch(message -> message.contains("P|claimed")));
    }

    private List<String> messagesSent(Player player) {
        List<String> result = new ArrayList<>();
        for(Invocation invocation : mockingDetails(player).getInvocations()) {
            if(invocation.getMethod().getName().equals("sendMessage")
                && invocation.getArguments().length == 1
                && invocation.getArguments()[0] instanceof String) {
                result.add((String) invocation.getArguments()[0]);
            }
        }
        return result;
    }

    private Claim claim(Faction owner, int minX, int maxX, int minZ, int maxZ) {
        return new Claim(owner, this.world, minX, maxX, minZ, maxZ);
    }

    private Claim claimAt(int x, int z) {
        return this.service.getClaimAt(new Location(this.world, x + 0.5D, 64D, z + 0.5D));
    }

    private Faction factionAt(int x, int z) {
        return this.service.getFactionAt(new Location(this.world, x + 0.5D, 64D, z + 0.5D));
    }

    private static final class FakeStorage implements ClaimsStorage {

        private ClaimsLoadResult result = new ClaimsLoadResult(Collections.emptyList(), false, true);
        private final List<List<Claim>> writes = new ArrayList<>();
        private int deleteAllCalls;
        private final List<FactionClaimChangeEvent> removeEvents = new ArrayList<>();

        @Override
        public ClaimsLoadResult load() {
            return this.result;
        }

        @Override
        public boolean write(List<Claim> claims) {
            this.writes.add(new ArrayList<>(claims));
            return true;
        }

        @Override
        public void deleteAll() {
            this.deleteAllCalls++;
        }

        @Override
        public void onClaimRemove(FactionClaimChangeEvent event) {
            this.removeEvents.add(event);
        }
    }

    private static final class FakeSettings implements ClaimsSettings {

        private int warzoneRadius = 8;
        private boolean mustConnect = true;
        private int buffer = 2;
        private boolean ignoreRoads = true;
        private double price = 0.5D;
        private double multiplier = 0.5D;
        private int minSize = 5;
        private int maxSize = 40;
        private int mapRadius = 32;

        @Override
        public int warzoneRadius(World.Environment environment) {
            return this.warzoneRadius;
        }

        @Override
        public boolean claimsMustBeConnected() {
            return this.mustConnect;
        }

        @Override
        public int claimBuffer() {
            return this.buffer;
        }

        @Override
        public boolean claimBufferIgnoreRoads() {
            return this.ignoreRoads;
        }

        @Override
        public double claimPricePerBlock() {
            return this.price;
        }

        @Override
        public double unclaimPriceMultiplier() {
            return this.multiplier;
        }

        @Override
        public int minClaimSize() {
            return this.minSize;
        }

        @Override
        public int maxClaimSize() {
            return this.maxSize;
        }

        @Override
        public int mapRadius() {
            return this.mapRadius;
        }
    }

    private static final class FakeMessages implements ClaimsMessages {

        @Override
        public String factionPrefix() {
            return "P|";
        }

        @Override
        public String claimCannotClaimWarzone() {
            return "cannot-warzone";
        }

        @Override
        public String claimOverlapping() {
            return "overlapping";
        }

        @Override
        public String claimBuffer() {
            return "buffer-<buffer>";
        }

        @Override
        public String claimMinSize() {
            return "min-<size>";
        }

        @Override
        public String claimMaxSize() {
            return "max-<size>";
        }

        @Override
        public String claimPositionOneSet() {
            return "pos1-<location>";
        }

        @Override
        public String claimPositionTwoSet() {
            return "pos2-<location>";
        }

        @Override
        public String claimPriceMessage() {
            return "price-<price>-<sizeX>-<sizeZ>-<size>";
        }

        @Override
        public String claimSelectionNotSet() {
            return "selection-not-set";
        }

        @Override
        public String claimNotConnected() {
            return "not-connected";
        }

        @Override
        public String claimNotEnoughMoney() {
            return "no-money";
        }

        @Override
        public String claimClaimed() {
            return "claimed-<location1>-<location2>-<player>";
        }

        @Override
        public String claimSelectionCleared() {
            return "selection-cleared";
        }

        @Override
        public String claimOnlyInOverworld() {
            return "overworld";
        }

        @Override
        public String claimLocationAlreadyClaimed() {
            return "already-claimed";
        }

        @Override
        public String disbandClaimMoneyRefunded() {
            return "disband-refund-<amount>";
        }

        @Override
        public String unclaimClaimMoneyRefunded() {
            return "unclaim-refund-<amount>";
        }

        @Override
        public String mapDisabled() {
            return "map-disabled";
        }

        @Override
        public String mapNoNearbyClaims() {
            return "map-none-<radius>";
        }

        @Override
        public String mapOwnerMessage() {
            return "map-owner-<faction>-<material>";
        }
    }

    private static final class FakeFactions implements ClaimsFactions {

        private final Map<Player, PlayerFaction> factions = new HashMap<>();

        @Override
        public PlayerFaction getPlayerFaction(Player player) {
            return this.factions.get(player);
        }
    }

    private static final class FakeSelection implements ClaimsSelection {

        private final Map<Player, Selection> selections = new HashMap<>();
        private final List<Player> removed = new ArrayList<>();

        @Override
        public Selection getSelection(Player player) {
            return this.selections.get(player);
        }

        @Override
        public void removeSelectionProcess(Player player) {
            this.removed.add(player);
        }
    }

    private static final class FakeGlass implements ClaimsGlass {

        private final List<Player> clearedSelection = new ArrayList<>();
        private final List<Location> clearedAt = new ArrayList<>();
        private final List<Location> mapPillars = new ArrayList<>();

        @Override
        public void generateSelectionPillar(Player player, Location location, Material material, byte data) {
        }

        @Override
        public void clearSelectionVisuals(Player player) {
            this.clearedSelection.add(player);
        }

        @Override
        public void clearSelectionVisualsAt(Player player, Location clicked) {
            this.clearedAt.add(clicked);
        }

        @Override
        public void generateMapPillar(Player player, Location location, Material material, byte data) {
            this.mapPillars.add(location);
        }

        @Override
        public void clearMapVisuals(Player player) {
        }
    }

    private static final class FakeEconomy implements ClaimsEconomy {

        private final List<Map.Entry<OfflinePlayer, Integer>> balances = new ArrayList<>();

        @Override
        public void addBalance(OfflinePlayer player, int amount) {
            this.balances.add(new java.util.AbstractMap.SimpleImmutableEntry<>(player, amount));
        }
    }

    private static final class FakeServer implements ClaimsServer {

        private final Map<UUID, OfflinePlayer> players = new HashMap<>();

        @Override
        public OfflinePlayer getOfflinePlayer(UUID uuid) {
            return this.players.get(uuid);
        }
    }

    private static final class FakeFormat implements TerritoryFormat {

        @Override
        public String locationNameWithoutY(Location location) {
            return "world:" + location.getBlockX() + "," + location.getBlockZ();
        }

        @Override
        public String materialName(Material material) {
            return material.name();
        }
    }

    private static final class FakeScheduler implements ClaimsScheduler {

        private final List<Runnable> tasks = new ArrayList<>();

        @Override
        public void async(Runnable runnable) {
            this.tasks.add(runnable);
        }

        private void runAll() {
            while(!this.tasks.isEmpty()) {
                this.tasks.remove(0).run();
            }
        }
    }

    private static final class FakeLog implements FactionsLog {

        private final List<String> messages = new ArrayList<>();

        @Override
        public void log(String message) {
            this.messages.add(message);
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
