package me.qiooip.lazarus.modules.sotw.bukkit;

import me.qiooip.lazarus.modules.sotw.support.FakeSotwAttackers;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwBroadcasts;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwClaims;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwItems;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwListenerRegistrar;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwMessages;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwPlayers;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwScheduler;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwScoreboard;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwSettings;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwSpawns;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTime;
import me.qiooip.lazarus.modules.sotw.support.FakeSotwTimers;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SotwServiceTest {

    private FakeSotwSettings settings;
    private FakeSotwTimers timers;
    private FakeSotwTime time;
    private FakeSotwClaims claims;
    private FakeSotwPlayers players;
    private FakeSotwScoreboard scoreboard;
    private FakeSotwBroadcasts broadcasts;
    private FakeSotwScheduler scheduler;
    private FakeSotwItems items;
    private FakeSotwSpawns spawns;
    private FakeSotwAttackers attackers;
    private FakeSotwMessages messages;
    private FakeSotwListenerRegistrar listeners;
    private SotwService service;

    @BeforeEach
    void setUp() {
        this.settings = new FakeSotwSettings();
        this.timers = new FakeSotwTimers();
        this.time = new FakeSotwTime();
        this.claims = new FakeSotwClaims();
        this.players = new FakeSotwPlayers();
        this.scoreboard = new FakeSotwScoreboard();
        this.broadcasts = new FakeSotwBroadcasts();
        this.scheduler = new FakeSotwScheduler();
        this.items = new FakeSotwItems();
        this.spawns = new FakeSotwSpawns();
        this.attackers = new FakeSotwAttackers();
        this.messages = new FakeSotwMessages();
        this.listeners = new FakeSotwListenerRegistrar();
        this.service = new SotwService(this.settings, this.timers, this.time, this.claims,
            this.players, this.scoreboard, this.broadcasts, this.scheduler, this.items,
            this.spawns, this.attackers, this.messages, this.listeners);
    }

    private Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("Player");
        return player;
    }

    private CommandSender sender() {
        CommandSender sender = mock(CommandSender.class);
        return sender;
    }

    private void captureSenderMessages(CommandSender sender, List<String> sent) {
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());
    }

    private Location location(int x, int y, int z) {
        Location location = mock(Location.class);
        when(location.getBlockX()).thenReturn(x);
        when(location.getBlockY()).thenReturn(y);
        when(location.getBlockZ()).thenReturn(z);
        return location;
    }

    private void enable(Player player) {
        this.timers.active = true;
        this.service.enableSotwForPlayer(player);
    }

    @Test
    void lifecycleRegistersOnceClearsEnabledOnStopAndKeepsHideState() {
        this.service.start();
        this.service.start();
        assertEquals(Collections.singletonList(this.service), this.listeners.registered);
        assertTrue(this.listeners.unregistered.isEmpty());

        Player player = this.player();
        this.enable(player);
        assertTrue(this.service.isPlayerSotwEnabled(player));

        this.service.stop();
        assertEquals(Collections.singletonList(this.service), this.listeners.unregistered);
        assertFalse(this.service.isPlayerSotwEnabled(player));
        assertEquals(0, this.timers.cancelCalls);

        this.service.stop();
        assertEquals(1, this.listeners.unregistered.size());
    }

    @Test
    void startSotwTimerRejectsWhileActive() {
        this.timers.active = true;
        CommandSender sender = this.sender();
        List<String> sent = new ArrayList<>();
        this.captureSenderMessages(sender, sent);

        this.service.startSotwTimer(sender, 60);

        assertEquals(Collections.singletonList("Palready-running"), sent);
        assertTrue(this.timers.activations.isEmpty());
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(0, this.scoreboard.updateAllCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(0, this.time.formatCalls);
    }

    @Test
    void startSotwTimerActivatesUpdatesScoreboardBroadcastsAndHidesAsync() {
        Player first = this.player();
        Player safe = this.player();
        this.players.online.addAll(Arrays.asList(first, safe));
        Location safeLocation = this.location(1, 2, 3);
        when(safe.getLocation()).thenReturn(safeLocation);
        this.claims.safezones.add(safeLocation);

        this.service.startSotwTimer(this.sender(), 75);

        assertEquals(Collections.singletonList(75), this.timers.activations);
        assertEquals(1, this.scoreboard.updateAllCalls);
        assertEquals(Collections.singletonList("started F75"), this.broadcasts.messages);
        assertEquals(75, this.time.lastSeconds);
        assertEquals(1, this.time.formatCalls);
        assertEquals(1, this.scheduler.tasks.size());
        assertTrue(this.players.actions.isEmpty());

        this.scheduler.runAll();

        assertEquals(2, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(first, this.players.actions.get(0).viewer);
        assertEquals(safe, this.players.actions.get(0).target);
        assertEquals(safe, this.players.actions.get(1).viewer);
        assertEquals(safe, this.players.actions.get(1).target);
    }

    @Test
    void startSotwTimerSkipsAsyncHidingWhenHideWasDisabled() {
        this.service.toggleSotwInvisibility(null, false);
        this.players.online.add(this.player());

        this.service.startSotwTimer(this.sender(), 10);

        assertEquals(Collections.singletonList(10), this.timers.activations);
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(1, this.scoreboard.updateAllCalls);
        assertEquals(Collections.singletonList("started F10"), this.broadcasts.messages);
    }

    @Test
    void stopSotwTimerGuardsAndActiveFlow() {
        CommandSender sender = this.sender();
        List<String> sent = new ArrayList<>();
        this.captureSenderMessages(sender, sent);

        this.service.stopSotwTimer(sender);

        assertEquals(Collections.singletonList("Pnot-running"), sent);
        assertTrue(this.scheduler.tasks.isEmpty());
        assertEquals(0, this.scoreboard.updateAllCalls);
        assertEquals(0, this.timers.cancelCalls);
        assertTrue(this.broadcasts.messages.isEmpty());

        sent.clear();
        Player player = this.player();
        this.players.online.add(player);
        this.enable(player);
        this.players.actions.clear();

        this.service.stopSotwTimer(sender);

        assertTrue(sent.isEmpty());
        assertEquals(1, this.scoreboard.updateAllCalls);
        assertEquals(1, this.timers.cancelCalls);
        assertFalse(this.timers.active);
        assertEquals(Collections.singletonList("ended"), this.broadcasts.messages);
        assertEquals(1, this.scheduler.tasks.size());
        assertFalse(this.service.isPlayerSotwEnabled(player));
        assertTrue(this.players.actions.isEmpty());

        this.scheduler.runAll();

        assertEquals(1, this.players.actions.size());
        assertEquals("show", this.players.actions.get(0).type);
        assertEquals(player, this.players.actions.get(0).viewer);
        assertEquals(player, this.players.actions.get(0).target);
    }

    @Test
    void enableSotwForPlayerGuardsAndUpdatesScoreboardOnce() {
        Player player = this.player();
        List<String> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(player).sendMessage(anyString());

        this.service.enableSotwForPlayer(player);
        assertEquals(Collections.singletonList("Pnot-running"), sent);
        assertTrue(this.scoreboard.updated.isEmpty());

        sent.clear();
        this.timers.active = true;
        this.service.enableSotwForPlayer(player);
        this.service.enableSotwForPlayer(player);

        assertEquals(Arrays.asList("Penabled", "Palready-enabled"), sent);
        assertEquals(Collections.singletonList(player), this.scoreboard.updated);
        assertTrue(this.service.isPlayerSotwEnabled(player));
    }

    @Test
    void protectionQueriesAndEnabledSetRetention() {
        Player player = this.player();
        assertFalse(this.service.isActive());
        assertFalse(this.service.isUnderSotwProtection(player));

        this.timers.active = true;
        assertTrue(this.service.isActive());
        assertTrue(this.service.isUnderSotwProtection(player));
        assertFalse(this.service.isPlayerSotwEnabled(player));

        this.service.enableSotwForPlayer(player);
        assertTrue(this.service.isPlayerSotwEnabled(player));
        assertFalse(this.service.isUnderSotwProtection(player));

        this.timers.active = false;
        assertTrue(this.service.isPlayerSotwEnabled(player));
        assertFalse(this.service.isUnderSotwProtection(player));

        this.timers.active = true;
        assertFalse(this.service.isUnderSotwProtection(player));

        this.service.stop();
        assertTrue(this.service.isUnderSotwProtection(player));
    }

    @Test
    void showSotwInvisiblePlayersUsesFreshOnlineQueriesAndSkipsVanishedTargets() {
        Player first = this.player();
        Player second = this.player();
        Player third = this.player();
        this.players.online.addAll(Arrays.asList(first, second, third));
        this.players.vanished.add(second);

        this.service.showSotwInvisiblePlayers();

        assertEquals(4, this.players.onlineCalls);
        assertEquals(9, this.players.vanishCalls);
        assertEquals(6, this.players.actions.size());
        for(FakeSotwPlayers.VisibilityAction action : this.players.actions) {
            assertEquals("show", action.type);
            assertFalse(action.target == second);
        }
        assertEquals(first, this.players.actions.get(0).viewer);
        assertEquals(first, this.players.actions.get(0).target);
        assertEquals(third, this.players.actions.get(1).target);
    }

    @Test
    void toggleSotwInvisibilityHidesSafezonesAndShowsNonVanished() {
        Player first = this.player();
        Player safe = this.player();
        Player vanished = this.player();
        this.players.online.addAll(Arrays.asList(first, safe, vanished));
        this.players.vanished.add(vanished);

        Location firstLocation = this.location(0, 0, 0);
        Location safeLocation = this.location(1, 0, 0);
        Location vanishedLocation = this.location(2, 0, 0);
        when(first.getLocation()).thenReturn(firstLocation);
        when(safe.getLocation()).thenReturn(safeLocation);
        when(vanished.getLocation()).thenReturn(vanishedLocation);
        this.claims.safezones.add(safeLocation);
        this.claims.safezones.add(vanishedLocation);

        CommandSender sender = this.sender();
        List<String> sent = new ArrayList<>();
        this.captureSenderMessages(sender, sent);

        this.service.toggleSotwInvisibility(sender, null);

        assertEquals(Collections.singletonList("Phide-off"), sent);
        assertEquals(9, this.players.vanishCalls);
        assertEquals(0, this.claims.safezoneCalls);
        assertEquals(6, this.players.actions.size());
        for(FakeSotwPlayers.VisibilityAction action : this.players.actions) {
            assertEquals("show", action.type);
            assertFalse(action.target == vanished);
        }

        this.players.actions.clear();
        this.service.toggleSotwInvisibility(sender, null);

        assertEquals(Arrays.asList("Phide-off", "Phide-on"), sent);
        assertEquals(18, this.players.vanishCalls);
        assertEquals(6, this.claims.safezoneCalls);
        assertEquals(3, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(first, this.players.actions.get(0).viewer);
        assertEquals(safe, this.players.actions.get(0).target);
        assertEquals("hide", this.players.actions.get(1).type);
        assertEquals(safe, this.players.actions.get(1).viewer);
        assertEquals(safe, this.players.actions.get(1).target);
        assertEquals("hide", this.players.actions.get(2).type);
        assertEquals(vanished, this.players.actions.get(2).viewer);
        assertEquals(safe, this.players.actions.get(2).target);

        this.players.actions.clear();
        this.service.toggleSotwInvisibility(sender, false);

        assertEquals(Arrays.asList("Phide-off", "Phide-on", "Phide-off"), sent);
        assertEquals(6, this.players.actions.size());
        assertTrue(this.players.actions.stream().allMatch(action -> action.type.equals("show")
            && action.target != vanished));
    }

    @Test
    void moveAndTeleportCheckBlockBoundarySameFactionHideFlagAndSafezone() {
        Player player = this.player();
        Location first = this.location(1, 2, 3);
        Location sameBlock = this.location(1, 2, 3);
        Location second = this.location(2, 2, 3);
        Player online = this.player();
        this.players.online.add(online);
        when(player.getLocation()).thenReturn(first);
        when(online.getLocation()).thenReturn(first);

        PlayerMoveEvent inactive = new PlayerMoveEvent(player, first, second);
        this.service.onPlayerMove(inactive);
        assertEquals(0, this.claims.sameFactionCalls);
        assertTrue(this.players.actions.isEmpty());

        this.timers.active = true;
        this.service.onPlayerMove(new PlayerMoveEvent(player, first, sameBlock));
        assertEquals(0, this.claims.sameFactionCalls);

        this.claims.sameFaction = true;
        this.service.onPlayerMove(new PlayerMoveEvent(player, first, second));
        assertEquals(1, this.claims.sameFactionCalls);
        assertEquals(first, this.claims.lastFrom);
        assertEquals(second, this.claims.lastTo);
        assertTrue(this.players.actions.isEmpty());

        this.claims.sameFaction = false;
        this.service.toggleSotwInvisibility(null, false);
        this.players.actions.clear();
        this.service.onPlayerMove(new PlayerMoveEvent(player, first, second));
        assertEquals(2, this.claims.sameFactionCalls);
        assertTrue(this.players.actions.isEmpty());

        this.service.toggleSotwInvisibility(null, true);
        this.players.actions.clear();
        this.players.online.add(player);
        this.claims.safezones.add(second);
        this.service.onPlayerMove(new PlayerMoveEvent(player, first, second));

        assertEquals(3, this.claims.sameFactionCalls);
        assertEquals(2, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(online, this.players.actions.get(0).viewer);
        assertEquals(player, this.players.actions.get(0).target);
        assertEquals(player, this.players.actions.get(1).viewer);
        assertEquals(player, this.players.actions.get(1).target);

        this.players.actions.clear();
        this.players.online.remove(player);
        this.service.toggleSotwInvisibility(null, true);
        this.players.actions.clear();
        this.timers.active = false;
        this.service.onPlayerTeleport(new PlayerTeleportEvent(player, first, second));
        assertTrue(this.players.actions.isEmpty());

        this.timers.active = true;
        this.service.onPlayerTeleport(new PlayerTeleportEvent(player, first, second));
        assertEquals(1, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(online, this.players.actions.get(0).viewer);

        this.players.actions.clear();
        Location third = this.location(3, 2, 3);
        this.service.onPlayerTeleport(new PlayerTeleportEvent(player, first, third));
        assertEquals(1, this.players.actions.size());
        assertEquals("show", this.players.actions.get(0).type);
    }

    @Test
    void onPlayerJoinHidesSafezonePlayersAndAlignsJoiningPlayerVisibility() {
        Player joining = this.player();
        Player safeOnline = this.player();
        Player outsideOnline = this.player();
        this.players.online.addAll(Arrays.asList(safeOnline, outsideOnline));
        Location safeLocation = this.location(1, 1, 1);
        Location outsideLocation = this.location(2, 2, 2);
        when(safeOnline.getLocation()).thenReturn(safeLocation);
        when(outsideOnline.getLocation()).thenReturn(outsideLocation);
        when(joining.getLocation()).thenReturn(safeLocation);
        this.claims.safezones.add(safeLocation);

        this.service.onPlayerJoin(new PlayerJoinEvent(joining, ""));
        assertTrue(this.players.actions.isEmpty());
        assertEquals(0, this.claims.safezoneCalls);

        this.timers.active = true;
        this.service.onPlayerJoin(new PlayerJoinEvent(joining, ""));

        assertEquals(3, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(joining, this.players.actions.get(0).viewer);
        assertEquals(safeOnline, this.players.actions.get(0).target);
        assertEquals("hide", this.players.actions.get(1).type);
        assertEquals(safeOnline, this.players.actions.get(1).viewer);
        assertEquals(joining, this.players.actions.get(1).target);
        assertEquals("hide", this.players.actions.get(2).type);
        assertEquals(outsideOnline, this.players.actions.get(2).viewer);
        assertEquals(joining, this.players.actions.get(2).target);

        this.players.actions.clear();
        when(joining.getLocation()).thenReturn(outsideLocation);
        this.service.onPlayerJoin(new PlayerJoinEvent(joining, ""));

        assertEquals(3, this.players.actions.size());
        assertEquals(safeOnline, this.players.actions.get(0).target);
        assertEquals("show", this.players.actions.get(1).type);
        assertEquals(safeOnline, this.players.actions.get(1).viewer);
        assertEquals(joining, this.players.actions.get(1).target);
        assertEquals(outsideOnline, this.players.actions.get(2).viewer);
        assertEquals(joining, this.players.actions.get(2).target);

        this.players.actions.clear();
        when(joining.getLocation()).thenReturn(safeLocation);
        this.players.vanished.add(joining);
        this.service.onPlayerJoin(new PlayerJoinEvent(joining, ""));
        assertEquals(1, this.players.actions.size());
        assertEquals("hide", this.players.actions.get(0).type);
        assertEquals(joining, this.players.actions.get(0).viewer);
        assertEquals(safeOnline, this.players.actions.get(0).target);
    }

    @Test
    void playerDamageAndEntityAttackRespectProtectionAndEnabledPlayers() {
        Player protectedPlayer = this.player();
        Player enabled = this.player();
        World world = mock(World.class);
        Location configuredSpawn = this.location(10, 64, 10);
        Location worldSpawn = this.location(0, 64, 0);
        when(protectedPlayer.getWorld()).thenReturn(world);
        when(world.getEnvironment()).thenReturn(Environment.NORMAL);
        when(world.getSpawnLocation()).thenReturn(worldSpawn);
        this.settings.spawns.put(Environment.NORMAL, configuredSpawn);
        this.timers.active = true;

        EntityDamageEvent fire = new EntityDamageEvent(protectedPlayer, DamageCause.FIRE, 1.0D);
        this.service.onPlayerDamage(fire);
        assertTrue(fire.isCancelled());
        verify(protectedPlayer, never()).teleport(any(Location.class));

        EntityDamageEvent inactive = new EntityDamageEvent(protectedPlayer, DamageCause.FIRE, 1.0D);
        this.timers.active = false;
        this.service.onPlayerDamage(inactive);
        assertFalse(inactive.isCancelled());
        this.timers.active = true;

        EntityDamageEvent voidEvent = new EntityDamageEvent(protectedPlayer, DamageCause.VOID, 1.0D);
        this.service.onPlayerDamage(voidEvent);
        assertTrue(voidEvent.isCancelled());
        verify(protectedPlayer).teleport(configuredSpawn);

        this.settings.spawns.put(Environment.NORMAL, null);
        EntityDamageEvent fallbackVoid = new EntityDamageEvent(protectedPlayer, DamageCause.VOID, 1.0D);
        this.service.onPlayerDamage(fallbackVoid);
        verify(protectedPlayer).teleport(worldSpawn);
        verify(protectedPlayer, org.mockito.Mockito.times(2)).sendMessage("Pvoid-fix");

        EntityDamageEvent nonPlayer = new EntityDamageEvent(mock(Entity.class), DamageCause.FIRE, 1.0D);
        this.service.onPlayerDamage(nonPlayer);
        assertFalse(nonPlayer.isCancelled());

        this.settings.spawns.put(Environment.NORMAL, configuredSpawn);
        this.enable(enabled);
        EntityDamageEvent enabledVoid = new EntityDamageEvent(enabled, DamageCause.VOID, 1.0D);
        this.service.onPlayerDamage(enabledVoid);
        assertFalse(enabledVoid.isCancelled());
        verify(enabled, never()).teleport(any(Location.class));

        EntityDamageByEntityEvent noAttacker = new EntityDamageByEntityEvent(protectedPlayer,
            protectedPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(noAttacker);
        assertFalse(noAttacker.isCancelled());
        assertEquals(1, this.attackers.calls);

        Player attacker = this.player();
        this.attackers.attacker = attacker;
        EntityDamageByEntityEvent cancelled = new EntityDamageByEntityEvent(attacker,
            protectedPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(cancelled);
        assertTrue(cancelled.isCancelled());

        this.enable(attacker);
        EntityDamageByEntityEvent bothEnabled = new EntityDamageByEntityEvent(attacker,
            protectedPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(bothEnabled);
        assertTrue(bothEnabled.isCancelled());

        this.enable(protectedPlayer);
        EntityDamageByEntityEvent allowed = new EntityDamageByEntityEvent(attacker,
            protectedPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(allowed);
        assertFalse(allowed.isCancelled());

        this.timers.active = false;
        EntityDamageByEntityEvent inactiveAttack = new EntityDamageByEntityEvent(attacker,
            protectedPlayer, DamageCause.ENTITY_ATTACK, 1.0D);
        int callsBefore = this.attackers.calls;
        this.service.onEntityDamageByEntity(inactiveAttack);
        assertFalse(inactiveAttack.isCancelled());
        assertEquals(callsBefore, this.attackers.calls);
    }

    @Test
    void entityDamageByEntityChecksAttackerOnlyForPlayerVictims() {
        this.timers.active = true;
        this.attackers.attacker = this.player();
        EntityDamageByEntityEvent nonPlayer = new EntityDamageByEntityEvent(this.attackers.attacker,
            mock(Entity.class), DamageCause.ENTITY_ATTACK, 1.0D);
        this.service.onEntityDamageByEntity(nonPlayer);
        assertEquals(0, this.attackers.calls);
        assertFalse(nonPlayer.isCancelled());
    }

    @Test
    void creatureSpawnHonorsActiveSettingAndAllowedReasons() {
        CreatureSpawnEvent inactive = mock(CreatureSpawnEvent.class);
        when(inactive.getSpawnReason()).thenReturn(SpawnReason.NATURAL);
        this.service.onCreatureSpawn(inactive);
        verify(inactive, never()).setCancelled(true);
        assertEquals(0, this.spawns.calls);

        this.timers.active = true;
        this.settings.spawnersOnly = false;
        CreatureSpawnEvent disabledSetting = mock(CreatureSpawnEvent.class);
        this.service.onCreatureSpawn(disabledSetting);
        verify(disabledSetting, never()).setCancelled(true);
        assertEquals(0, this.spawns.calls);

        this.settings.spawnersOnly = true;
        this.spawns.allowed.add(SpawnReason.SPAWNER);
        CreatureSpawnEvent allowed = mock(CreatureSpawnEvent.class);
        when(allowed.getSpawnReason()).thenReturn(SpawnReason.SPAWNER);
        this.service.onCreatureSpawn(allowed);
        verify(allowed, never()).setCancelled(true);
        assertEquals(1, this.spawns.calls);
        assertEquals(SpawnReason.SPAWNER, this.spawns.lastReason);

        CreatureSpawnEvent denied = mock(CreatureSpawnEvent.class);
        when(denied.getSpawnReason()).thenReturn(SpawnReason.NATURAL);
        this.service.onCreatureSpawn(denied);
        verify(denied).setCancelled(true);
        assertEquals(2, this.spawns.calls);
    }

    @Test
    void entityDeathMovesDropsToKillerInventoryOrGroundAndClearsDrops() {
        this.timers.active = true;
        ItemStack first = mock(ItemStack.class);
        ItemStack second = mock(ItemStack.class);
        Location deathLocation = this.location(4, 5, 6);
        World world = mock(World.class);
        when(deathLocation.getWorld()).thenReturn(world);

        LivingEntity entity = mock(LivingEntity.class);
        Player killer = this.player();
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(killer.getInventory()).thenReturn(inventory);
        when(entity.getKiller()).thenReturn(killer);
        when(entity.getLocation()).thenReturn(deathLocation);
        when(inventory.firstEmpty()).thenReturn(3);

        List<ItemStack> inventoryDrops = new ArrayList<>(Arrays.asList(first, second));
        EntityDeathEvent inventoryEvent = new EntityDeathEvent(entity, inventoryDrops, 0);
        this.service.onEntityDeath(inventoryEvent);

        verify(inventory).addItem(first);
        verify(inventory).addItem(second);
        assertTrue(inventoryEvent.getDrops().isEmpty());
        verify(world, never()).dropItemNaturally(any(Location.class), any(ItemStack.class));

        when(inventory.firstEmpty()).thenReturn(-1);
        List<ItemStack> fullDrops = new ArrayList<>(Arrays.asList(first, second));
        EntityDeathEvent fullEvent = new EntityDeathEvent(entity, fullDrops, 0);
        this.service.onEntityDeath(fullEvent);

        verify(world).dropItemNaturally(deathLocation, first);
        verify(world).dropItemNaturally(deathLocation, second);
        assertTrue(fullEvent.getDrops().isEmpty());

        List<ItemStack> inactiveDrops = new ArrayList<>(Collections.singletonList(first));
        this.timers.active = false;
        EntityDeathEvent inactiveEvent = new EntityDeathEvent(entity, inactiveDrops, 0);
        this.service.onEntityDeath(inactiveEvent);
        assertEquals(1, inactiveEvent.getDrops().size());

        this.timers.active = true;
        when(entity.getKiller()).thenReturn(null);
        List<ItemStack> noKillerDrops = new ArrayList<>(Collections.singletonList(first));
        EntityDeathEvent noKillerEvent = new EntityDeathEvent(entity, noKillerDrops, 0);
        this.service.onEntityDeath(noKillerEvent);
        assertEquals(1, noKillerEvent.getDrops().size());
        verify(world, org.mockito.Mockito.times(2)).dropItemNaturally(any(Location.class),
            any(ItemStack.class));
    }

    @Test
    void blockBreakAutoInventoryHandlesInventoryFullSilkTouchOreAndGuards() {
        this.timers.active = true;
        Player player = this.player();
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        ItemStack tool = mock(ItemStack.class);
        when(player.getItemInHand()).thenReturn(tool);
        Block block = mock(Block.class);
        when(block.getType()).thenReturn(Material.STONE);
        World world = mock(World.class);
        Location blockLocation = this.location(8, 9, 10);
        when(block.getWorld()).thenReturn(world);
        when(block.getLocation()).thenReturn(blockLocation);
        ItemStack first = mock(ItemStack.class);
        ItemStack second = mock(ItemStack.class);
        this.items.drops.addAll(Arrays.asList(first, second));
        this.items.silkTouch = false;
        this.items.ore = false;
        when(inventory.firstEmpty()).thenReturn(4);

        BlockBreakEvent event = new BlockBreakEvent(block, player);
        event.setExpToDrop(7);
        this.service.onBlockBreak(event);

        assertTrue(event.isCancelled());
        verify(block).setType(Material.AIR);
        assertEquals(Arrays.asList("damage", "drops", "hasEnchantment", "isOre", "statistic"),
            this.items.calls);
        assertEquals(player, this.items.damagedPlayer);
        assertEquals(tool, this.items.blockDropsItem);
        assertEquals(block, this.items.blockDropsBlock);
        assertEquals(Enchantment.SILK_TOUCH, this.items.lastEnchantment);
        verify(inventory).addItem(first);
        verify(inventory).addItem(second);
        verify(player).giveExp(7);
        assertEquals(Material.STONE, this.items.statisticMaterial);
        verify(world, never()).dropItemNaturally(any(Location.class), any(ItemStack.class));
        verify(player).giveExp(7);

        this.items.calls.clear();
        this.items.hasEnchantmentCalls = 0;
        when(inventory.firstEmpty()).thenReturn(-1);
        BlockBreakEvent fullEvent = new BlockBreakEvent(block, player);
        fullEvent.setExpToDrop(7);
        this.service.onBlockBreak(fullEvent);
        verify(world).dropItemNaturally(blockLocation, first);
        verify(world).dropItemNaturally(blockLocation, second);
        verify(inventory, org.mockito.Mockito.times(1)).addItem(first);
        verify(player, org.mockito.Mockito.times(2)).giveExp(7);

        this.items.calls.clear();
        this.items.hasEnchantmentCalls = 0;
        this.items.silkTouch = false;
        this.items.ore = true;
        when(block.getType()).thenReturn(Material.DIAMOND_ORE);
        when(inventory.firstEmpty()).thenReturn(1);
        BlockBreakEvent oreEvent = new BlockBreakEvent(block, player);
        oreEvent.setExpToDrop(7);
        this.service.onBlockBreak(oreEvent);
        assertEquals(2, this.items.hasEnchantmentCalls);
        assertEquals(Arrays.asList("damage", "drops", "hasEnchantment", "isOre", "hasEnchantment",
            "statistic"), this.items.calls);
        verify(player, org.mockito.Mockito.times(3)).giveExp(7);

        this.items.calls.clear();
        this.items.hasEnchantmentCalls = 0;
        this.items.silkTouch = true;
        this.items.ore = true;
        BlockBreakEvent silkOreEvent = new BlockBreakEvent(block, player);
        silkOreEvent.setExpToDrop(7);
        this.service.onBlockBreak(silkOreEvent);
        assertEquals(Arrays.asList("damage", "drops", "hasEnchantment", "isOre", "hasEnchantment"),
            this.items.calls);
        verify(player, org.mockito.Mockito.times(3)).giveExp(7);

        this.items.calls.clear();
        this.items.hasEnchantmentCalls = 0;
        this.items.silkTouch = true;
        this.items.ore = false;
        when(block.getType()).thenReturn(Material.STONE);
        BlockBreakEvent silkStoneEvent = new BlockBreakEvent(block, player);
        silkStoneEvent.setExpToDrop(7);
        this.service.onBlockBreak(silkStoneEvent);
        assertEquals(Arrays.asList("damage", "drops", "hasEnchantment", "isOre", "statistic"),
            this.items.calls);
        verify(player, org.mockito.Mockito.times(3)).giveExp(7);

        this.items.calls.clear();
        when(player.getGameMode()).thenReturn(GameMode.CREATIVE);
        BlockBreakEvent creative = new BlockBreakEvent(block, player);
        this.service.onBlockBreak(creative);
        assertFalse(creative.isCancelled());
        assertTrue(this.items.calls.isEmpty());

        when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        when(block.getType()).thenReturn(Material.LOG);
        BlockBreakEvent logEvent = new BlockBreakEvent(block, player);
        this.service.onBlockBreak(logEvent);
        assertFalse(logEvent.isCancelled());
        assertTrue(this.items.calls.isEmpty());

        this.timers.active = false;
        when(block.getType()).thenReturn(Material.STONE);
        BlockBreakEvent inactive = new BlockBreakEvent(block, player);
        this.service.onBlockBreak(inactive);
        assertFalse(inactive.isCancelled());
        assertTrue(this.items.calls.isEmpty());
    }

    @Test
    void eventAnnotationsKeepPrioritiesAndIgnoreCancelledFlags() throws Exception {
        assertHandler("onPlayerMove", true, EventPriority.NORMAL);
        assertHandler("onPlayerTeleport", true, EventPriority.NORMAL);
        assertHandler("onEntityDeath", false, EventPriority.NORMAL);
        assertHandler("onBlockBreak", true, EventPriority.HIGH);
        assertHandler("onPlayerDamage", true, EventPriority.LOW);
        assertHandler("onEntityDamageByEntity", true, EventPriority.LOW);
        assertHandler("onCreatureSpawn", true, EventPriority.NORMAL);
        assertHandler("onPlayerJoin", false, EventPriority.NORMAL);
    }

    private void assertHandler(String name, boolean ignoreCancelled, EventPriority priority) {
        Method found = null;
        for(Method method : SotwService.class.getMethods()) {
            if(method.getName().equals(name)) found = method;
        }
        assertTrue(found != null, name);
        EventHandler annotation = found.getAnnotation(EventHandler.class);
        assertTrue(annotation != null, name);
        assertEquals(ignoreCancelled, annotation.ignoreCancelled(), name);
        assertEquals(priority, annotation.priority(), name);
        assertNull(found.getAnnotation(Deprecated.class));
    }
}
