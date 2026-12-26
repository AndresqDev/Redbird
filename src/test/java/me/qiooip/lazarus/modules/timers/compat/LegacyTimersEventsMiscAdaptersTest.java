package me.qiooip.lazarus.modules.timers.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.abilities.AbilityType;
import me.qiooip.lazarus.classes.manager.PvpClass;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersAbility;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersEvents;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersExecutor;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersExecutorFactory;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersFaction;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersFactions;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersFormatting;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersGames;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersGlass;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersLog;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersLogout;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersPvpClass;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersScoreboard;
import me.qiooip.lazarus.compat.lazarus.LegacyTimersTeleport;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.glass.GlassManager;
import me.qiooip.lazarus.glass.GlassManager.GlassType;
import me.qiooip.lazarus.handlers.event.LazarusKickEvent;
import me.qiooip.lazarus.modules.eotw.api.EotwApi;
import me.qiooip.lazarus.modules.purge.api.PurgeApi;
import me.qiooip.lazarus.modules.sotw.api.SotwApi;
import me.qiooip.lazarus.modules.timers.api.TimersGlassType;
import me.qiooip.lazarus.modules.timers.api.TimersTask;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import me.qiooip.lazarus.modules.timers.support.TimersTestFixture;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.timer.Timer;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.event.TimerActivateEvent;
import me.qiooip.lazarus.timer.event.TimerCancelEvent;
import me.qiooip.lazarus.timer.event.TimerExpireEvent;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.PlayerUtils;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyTimersEventsMiscAdaptersTest {

    @Test
    void eventsAdapterBuildsLegacyEventsAndHonorsCancellation() throws Exception {
        Object oldManager = getStatic(TimerManager.class, "instance");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            TimerManager manager = mock(TimerManager.class);
            Timer timer = mock(Timer.class);
            UUID uuid = UUID.randomUUID();
            when(manager.getTimerByName("TestTimer")).thenReturn(timer);
            setStatic(TimerManager.class, "instance", manager);
            LegacyTimersEvents events = new LegacyTimersEvents();

            assertFalse(events.activate(uuid, "TestTimer", 12));
            assertEquals(1, bukkit.events().size());
            TimerActivateEvent activate = (TimerActivateEvent) bukkit.events().get(0);
            assertEquals(uuid, activate.getUuid());
            assertSame(timer, activate.getTimer());
            assertEquals(12, activate.getDelay());
            assertFalse(activate.isCancelled());

            bukkit.beforeDispatch = event -> {
                if(event instanceof TimerActivateEvent) {
                    ((TimerActivateEvent) event).setCancelled(true);
                }
            };
            assertTrue(events.activate(uuid, "TestTimer", 5));

            events.cancel(uuid, "TestTimer");
            TimerCancelEvent cancel = (TimerCancelEvent) bukkit.events().get(2);
            assertEquals(uuid, cancel.getUuid());
            assertSame(timer, cancel.getTimer());

            events.expire(uuid, "TestTimer");
            TimerExpireEvent expire = (TimerExpireEvent) bukkit.events().get(3);
            assertEquals(uuid, expire.getUuid());
            assertSame(timer, expire.getTimer());
        } finally {
            setStatic(TimerManager.class, "instance", oldManager);
        }
    }

    @Test
    void formattingAbilityPvpClassAndPlayersAdapters() {
        LegacyTimersFormatting formatting = new LegacyTimersFormatting();
        for(TimersTimeFormat format : TimersTimeFormat.values()) {
            assertEquals(StringUtils.formatTime(12345L, FormatType.valueOf(format.name())),
                formatting.formatTime(12345L, format));
        }
        assertEquals(Color.translate("&aHello"), formatting.translateColors("&aHello"));

        LegacyTimersAbility ability = new LegacyTimersAbility(AbilityType.RAGE);
        LegacyTimersAbility same = new LegacyTimersAbility(AbilityType.RAGE);
        assertEquals("RAGE", ability.id());
        assertEquals(AbilityType.RAGE.getDisplayName(), ability.displayName());
        assertEquals(ability, same);
        assertEquals(ability.hashCode(), same.hashCode());
        assertFalse(ability.equals(new LegacyTimersAbility(AbilityType.COMBO)));
        assertSame(AbilityType.RAGE, ability.abilityType());

        PvpClass pvpClass = mock(PvpClass.class);
        when(pvpClass.getName()).thenReturn("Archer");
        LegacyTimersPvpClass wrappedClass = new LegacyTimersPvpClass(pvpClass);
        assertEquals("Archer", wrappedClass.name());
        assertSame(pvpClass, wrappedClass.pvpClass());
        UUID uuid = UUID.randomUUID();
        wrappedClass.activate(uuid);
        verify(pvpClass).activateClass(uuid);

        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Player player = mock(Player.class);
            when(bukkit.server().getPlayer(uuid)).thenReturn(player);
            LegacyTimersPlayers players = new LegacyTimersPlayers();
            assertSame(player, players.getPlayer(uuid));
            assertNull(players.getPlayer(UUID.randomUUID()));
        }
    }

    @Test
    void factionAdaptersDelegateAndFilterPlayerFactions() throws Exception {
        Object oldManager = getStatic(FactionsManager.class, "instance");
        try {
            FactionsManager manager = mock(FactionsManager.class);
            setStatic(FactionsManager.class, "instance", manager);
            UUID factionId = UUID.randomUUID();
            PlayerFaction faction = mock(PlayerFaction.class);
            when(faction.getId()).thenReturn(factionId);
            when(faction.getDtr()).thenReturn(1.25D);
            when(faction.getMaxDtr()).thenReturn(3.5D);
            when(faction.isFrozen()).thenReturn(true);
            Faction systemFaction = mock(Faction.class);
            Map<UUID, Faction> factions = new LinkedHashMap<>();
            factions.put(factionId, faction);
            factions.put(UUID.randomUUID(), systemFaction);
            when(manager.getFactions()).thenReturn(factions);
            when(manager.getPlayerFactionByUuid(factionId)).thenReturn(faction);
            when(manager.getPlayerFactionByUuid(UUID.randomUUID())).thenReturn(null);
            Player player = mock(Player.class);

            LegacyTimersFactions adapter = new LegacyTimersFactions();
            assertEquals(1, adapter.playerFactions().size());
            assertEquals(factionId, adapter.playerFactions().get(0).id());
            assertNull(adapter.playerFaction(UUID.randomUUID()));
            assertTrue(adapter.playerFaction(factionId) instanceof LegacyTimersFaction);
            adapter.removeStuckInitialLocation(player);
            verify(manager).removeStuckInitialLocation(player);

            LegacyTimersFaction wrapped = new LegacyTimersFaction(faction);
            assertEquals(factionId, wrapped.id());
            assertEquals(1.25D, wrapped.dtr());
            assertEquals(3.5D, wrapped.maxDtr());
            assertTrue(wrapped.frozen());
            wrapped.setDtr(2.5D);
            verify(faction).setDtr(2.5D);
            wrapped.clearRallyLocation();
            verify(faction).setRallyLocation(null);
            wrapped.sendMessage("hello");
            verify(faction).sendMessage("hello");
            assertEquals(wrapped, new LegacyTimersFaction(faction));
            assertEquals(wrapped.hashCode(), new LegacyTimersFaction(faction).hashCode());
            assertFalse(wrapped.equals("other"));
            assertSame(faction, wrapped.faction());
        } finally {
            setStatic(FactionsManager.class, "instance", oldManager);
        }
    }

    @Test
    void claimsGlassTeleportScoreboardGamesAndLogoutAdapters() throws Exception {
        Object oldClaim = getStatic(ClaimManager.class, "instance");
        Object oldScoreboard = getStatic(ScoreboardManager.class, "instance");
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        Object oldMeta = getStatic(PlayerUtils.class, "TRUE_METADATA_VALUE");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            ClaimManager claimManager = mock(ClaimManager.class);
            setStatic(ClaimManager.class, "instance", claimManager);
            Faction faction = mock(Faction.class);
            Player player = mock(Player.class);
            Location location = mock(Location.class);
            when(claimManager.getFactionAt(player)).thenReturn(faction);
            when(claimManager.getFactionAt(location)).thenReturn(faction);
            when(faction.isSafezone()).thenReturn(true, false);
            LegacyTimersClaims claims = new LegacyTimersClaims();
            assertTrue(claims.isSafezone(player));
            assertFalse(claims.isSafezone(location));

            Lazarus plugin = mock(Lazarus.class);
            setStatic(Lazarus.class, "instance", plugin);
            GlassManager glassManager = mock(GlassManager.class);
            when(plugin.getGlassManager()).thenReturn(glassManager);
            LegacyTimersGlass glass = new LegacyTimersGlass();
            glass.clearGlassVisuals(player, TimersGlassType.SPAWN_WALL);
            glass.clearGlassVisuals(player, TimersGlassType.CLAIM_WALL);
            verify(glassManager).clearGlassVisuals(player, GlassType.SPAWN_WALL);
            verify(glassManager).clearGlassVisuals(player, GlassType.CLAIM_WALL);

            World world = mock(World.class);
            when(location.getBlockX()).thenReturn(4);
            when(location.getBlockZ()).thenReturn(8);
            when(location.getWorld()).thenReturn(world);
            when(world.isChunkLoaded(0, 0)).thenReturn(true);
            LegacyTimersTeleport teleport = new LegacyTimersTeleport();
            teleport.teleportWithChunkLoad(player, location);
            verify(player).teleport(location);

            ScoreboardManager scoreboardManager = mock(ScoreboardManager.class);
            setStatic(ScoreboardManager.class, "instance", scoreboardManager);
            LegacyTimersScoreboard scoreboard = new LegacyTimersScoreboard();
            scoreboard.updateTabRelations(player, true);
            verify(scoreboardManager).updateTabRelations(player, true);
            scoreboard.updateTabRelationsOnline(false);
            verify(scoreboardManager).updateTabRelations(Collections.<Player>emptyList(), false);

            EotwApi eotw = mock(EotwApi.class);
            SotwApi sotw = mock(SotwApi.class);
            PurgeApi purge = mock(PurgeApi.class);
            when(plugin.getEotwHandler()).thenReturn(eotw);
            when(plugin.getSotwHandler()).thenReturn(sotw);
            when(plugin.getPurgeHandler()).thenReturn(purge);
            when(eotw.isActive()).thenReturn(true);
            when(sotw.isPlayerSotwEnabled(player)).thenReturn(true);
            LegacyTimersGames games = new LegacyTimersGames();
            assertTrue(games.eotwActive());
            games.startEotw(25);
            assertTrue(games.isPlayerSotwEnabled(player));
            games.showSotwInvisiblePlayers();
            games.startPurge(70);
            verify(eotw).startEotw(25);
            verify(sotw).showSotwInvisiblePlayers();
            verify(purge).startPurge(70);

            FixedMetadataValue metadata = mock(FixedMetadataValue.class);
            setStatic(PlayerUtils.class, "TRUE_METADATA_VALUE", metadata);
            String oldKick = me.qiooip.lazarus.config.Language.LOGOUT_KICK_MESSAGE;
            me.qiooip.lazarus.config.Language.LOGOUT_KICK_MESSAGE = "kicked";
            try {
                LegacyTimersLogout logout = new LegacyTimersLogout();
                logout.logout(player);
                verify(player).setMetadata("logout", metadata);
                verify(player).kickPlayer("kicked");

                bukkit.beforeDispatch = event -> {
                    if(event instanceof LazarusKickEvent) {
                        ((LazarusKickEvent) event).setCancelled(true);
                    }
                };
                Player cancelledPlayer = mock(Player.class);
                logout.logout(cancelledPlayer);
                verify(cancelledPlayer).setMetadata("logout", metadata);
                verify(cancelledPlayer, never()).kickPlayer(anyString());
            } finally {
                me.qiooip.lazarus.config.Language.LOGOUT_KICK_MESSAGE = oldKick;
            }
        } finally {
            setStatic(ClaimManager.class, "instance", oldClaim);
            setStatic(ScoreboardManager.class, "instance", oldScoreboard);
            setStatic(Lazarus.class, "instance", oldLazarus);
            setStatic(PlayerUtils.class, "TRUE_METADATA_VALUE", oldMeta);
        }
    }

    @Test
    void broadcastsLogAndSchedulerAdapters() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            setStatic(Lazarus.class, "instance", plugin);
            ConsoleCommandSender console = bukkit.server().getConsoleSender();
            LegacyTimersBroadcasts broadcasts = new LegacyTimersBroadcasts();
            broadcasts.send("hello");
            verify(console).sendMessage("hello");
            broadcasts.send("");
            verify(console, never()).sendMessage("");

            LegacyTimersLog log = new LegacyTimersLog();
            log.log("logged");
            verify(plugin).log("logged");

            BukkitTask task = mock(BukkitTask.class);
            AtomicBoolean syncRan = new AtomicBoolean();
            AtomicBoolean asyncRan = new AtomicBoolean();
            BukkitScheduler scheduler = bukkit.scheduler();
            when(scheduler.runTask(eq(plugin), any(Runnable.class))).thenAnswer(invocation -> {
                ((Runnable) invocation.getArgument(1)).run();
                return task;
            });
            when(scheduler.runTaskAsynchronously(eq(plugin), any(Runnable.class))).thenAnswer(invocation -> {
                ((Runnable) invocation.getArgument(1)).run();
                return task;
            });
            LegacyTimersScheduler adapter = new LegacyTimersScheduler();
            adapter.sync(() -> syncRan.set(true));
            adapter.async(() -> asyncRan.set(true));
            assertTrue(syncRan.get());
            assertTrue(asyncRan.get());
            verify(scheduler).runTask(eq(plugin), any(Runnable.class));
            verify(scheduler).runTaskAsynchronously(eq(plugin), any(Runnable.class));
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void executorAdapterCreatesSingleNamedThreadWithRemoveOnCancel() throws Exception {
        LegacyTimersExecutor executor = (LegacyTimersExecutor) new LegacyTimersExecutorFactory().create();
        try {
            assertEquals(1, executor.executor().getCorePoolSize());
            assertTrue(executor.executor().getRemoveOnCancelPolicy());

            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<String> threadName = new AtomicReference<>();
            TimersTask task = executor.schedule(() -> {
                threadName.set(Thread.currentThread().getName());
                latch.countDown();
            }, 10L, TimeUnit.MILLISECONDS);
            long delay = task.getDelay(TimeUnit.MILLISECONDS);
            assertTrue(delay >= 0L && delay <= 10L);
            assertTrue(latch.await(5, TimeUnit.SECONDS));
            assertTrue(threadName.get().startsWith("Timer Thread - "));

            CountDownLatch cancelled = new CountDownLatch(1);
            TimersTask pending = executor.schedule(cancelled::countDown, 10L, TimeUnit.SECONDS);
            assertTrue(pending.cancel(true));
            assertFalse(cancelled.await(50, TimeUnit.MILLISECONDS));
        } finally {
            executor.shutdownNow();
        }
    }

    private static Object getStatic(Class<?> type, String fieldName) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setStatic(Class<?> type, String fieldName, Object value) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(null, value);
    }
}
