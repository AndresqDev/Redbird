package me.qiooip.lazarus.modules.factions.compat;

import com.mongodb.client.MongoCollection;
import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsClaims;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsDeathbanListener;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsListeners;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsLocations;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsLog;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsMessages;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsMongoCollections;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsScoreboards;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsServer;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsSettings;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsTimers;
import me.qiooip.lazarus.compat.lazarus.LegacyFactionsWiring;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.database.MongoManager;
import me.qiooip.lazarus.database.impl.MongoFactionsManager;
import me.qiooip.lazarus.deathban.event.PlayerDeathbanEvent;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.FactionsManager;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.factions.claim.FactionMap;
import me.qiooip.lazarus.factions.event.FactionClaimChangeEvent.ClaimChangeReason;
import me.qiooip.lazarus.factions.listeners.BlockEventListener;
import me.qiooip.lazarus.factions.listeners.EntityEventListener;
import me.qiooip.lazarus.factions.listeners.PlayerEventListener;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.FactionsModule;
import me.qiooip.lazarus.modules.factions.api.FactionsDeathbanHandler;
import me.qiooip.lazarus.modules.factions.api.FactionsScheduler;
import me.qiooip.lazarus.modules.factions.api.FactionsTask;
import me.qiooip.lazarus.modules.factions.support.TestBukkitServer;
import me.qiooip.lazarus.modules.factions.support.TestPlayer;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.cooldown.CooldownTimer;
import me.qiooip.lazarus.timer.cooldown.DtrRegenTimer;
import me.qiooip.lazarus.timer.cooldown.FactionFreezeTimer;
import me.qiooip.lazarus.timer.cooldown.FactionRallyTimer;
import me.qiooip.lazarus.timer.scoreboard.HomeTimer;
import me.qiooip.lazarus.utils.StringUtils;
import org.bson.Document;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacyFactionsAdaptersTest {

    @Test
    void settingsReadLiveConfigFields() {
        int oldAuto = Config.FACTIONS_AUTO_SAVE;
        boolean oldShow = Config.SHOW_FACTION_INFO_ON_JOIN;
        double oldMin = Config.FACTION_MIN_DTR;
        int oldRename = Config.FACTION_RENAME_COOLDOWN;
        int oldStuck = Config.FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS;
        try {
            Config.FACTIONS_AUTO_SAVE = 12;
            Config.SHOW_FACTION_INFO_ON_JOIN = true;
            Config.FACTION_MIN_DTR = -5.5D;
            Config.FACTION_RENAME_COOLDOWN = 17;
            Config.FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS = 64;
            LegacyFactionsSettings settings = new LegacyFactionsSettings();
            assertEquals(12, settings.autoSaveMinutes());
            assertTrue(settings.showFactionInfoOnJoin());
            assertEquals(-5.5D, settings.factionMinDtr());
            assertEquals(17, settings.factionRenameCooldownSeconds());
            assertEquals(64, settings.stuckAllowedMovementRadiusSquared());
            Config.FACTIONS_AUTO_SAVE = 99;
            Config.SHOW_FACTION_INFO_ON_JOIN = false;
            Config.FACTION_MIN_DTR = -1.5D;
            Config.FACTION_RENAME_COOLDOWN = 3;
            Config.FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS = 9;
            assertEquals(99, settings.autoSaveMinutes());
            assertFalse(settings.showFactionInfoOnJoin());
            assertEquals(-1.5D, settings.factionMinDtr());
            assertEquals(3, settings.factionRenameCooldownSeconds());
            assertEquals(9, settings.stuckAllowedMovementRadiusSquared());
        } finally {
            Config.FACTIONS_AUTO_SAVE = oldAuto;
            Config.SHOW_FACTION_INFO_ON_JOIN = oldShow;
            Config.FACTION_MIN_DTR = oldMin;
            Config.FACTION_RENAME_COOLDOWN = oldRename;
            Config.FACTION_STUCK_ALLOWED_MOVEMENT_RADIUS = oldStuck;
        }
    }

    @Test
    void messagesReadLiveLanguageFields() {
        String oldPrefix = Language.FACTION_PREFIX;
        String oldCreate = Language.FACTIONS_CREATE_COOLDOWN;
        String oldRename = Language.FACTIONS_RENAME_COOLDOWN;
        String oldSpyEnabled = Language.FACTIONS_CHATSPY_ENABLED;
        String oldSpyDisabled = Language.FACTIONS_CHATSPY_DISABLED;
        String oldSpyFormat = Language.FACTIONS_CHATSPY_FORMAT;
        String oldOnline = Language.FACTIONS_MEMBER_ONLINE;
        String oldOffline = Language.FACTIONS_MEMBER_OFFLINE;
        try {
            Language.FACTION_PREFIX = "P";
            Language.FACTIONS_CREATE_COOLDOWN = "create";
            Language.FACTIONS_RENAME_COOLDOWN = "rename";
            Language.FACTIONS_CHATSPY_ENABLED = "on";
            Language.FACTIONS_CHATSPY_DISABLED = "off";
            Language.FACTIONS_CHATSPY_FORMAT = "format";
            Language.FACTIONS_MEMBER_ONLINE = "online";
            Language.FACTIONS_MEMBER_OFFLINE = "offline";
            LegacyFactionsMessages messages = new LegacyFactionsMessages();
            assertEquals("P", messages.factionPrefix());
            assertEquals("create", messages.createCooldown());
            assertEquals("rename", messages.renameCooldown());
            assertEquals("on", messages.chatSpyEnabled());
            assertEquals("off", messages.chatSpyDisabled());
            assertEquals("format", messages.chatSpyFormat());
            assertEquals("online", messages.memberOnline());
            assertEquals("offline", messages.memberOffline());
            Language.FACTION_PREFIX = "P2";
            Language.FACTIONS_CREATE_COOLDOWN = "create2";
            Language.FACTIONS_RENAME_COOLDOWN = "rename2";
            Language.FACTIONS_CHATSPY_ENABLED = "on2";
            Language.FACTIONS_CHATSPY_DISABLED = "off2";
            Language.FACTIONS_CHATSPY_FORMAT = "format2";
            Language.FACTIONS_MEMBER_ONLINE = "online2";
            Language.FACTIONS_MEMBER_OFFLINE = "offline2";
            assertEquals("P2", messages.factionPrefix());
            assertEquals("create2", messages.createCooldown());
            assertEquals("rename2", messages.renameCooldown());
            assertEquals("on2", messages.chatSpyEnabled());
            assertEquals("off2", messages.chatSpyDisabled());
            assertEquals("format2", messages.chatSpyFormat());
            assertEquals("online2", messages.memberOnline());
            assertEquals("offline2", messages.memberOffline());
        } finally {
            Language.FACTION_PREFIX = oldPrefix;
            Language.FACTIONS_CREATE_COOLDOWN = oldCreate;
            Language.FACTIONS_RENAME_COOLDOWN = oldRename;
            Language.FACTIONS_CHATSPY_ENABLED = oldSpyEnabled;
            Language.FACTIONS_CHATSPY_DISABLED = oldSpyDisabled;
            Language.FACTIONS_CHATSPY_FORMAT = oldSpyFormat;
            Language.FACTIONS_MEMBER_ONLINE = oldOnline;
            Language.FACTIONS_MEMBER_OFFLINE = oldOffline;
        }
    }

    @Test
    void serverDelegatesBukkitPlayerOfflinePlayerAndConsole() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            TestPlayer player = new TestPlayer("Player");
            bukkit.registerOnline(player);
            LegacyFactionsServer server = new LegacyFactionsServer();
            assertSame(player.asPlayer(), server.getPlayer(player.getUniqueId()));
            assertSame(player.asPlayer(), server.getOfflinePlayer(player.getName()));
            assertSame(bukkit.server().getConsoleSender(), server.consoleSender());
        }
    }

    @Test
    void schedulerDelegatesTasksAndCancelsReturnedTask() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            setStatic(Lazarus.class, "instance", plugin);
            BukkitTask bukkitTask = mock(BukkitTask.class);
            when(bukkit.scheduler().runTaskTimerAsynchronously(eq(plugin), any(Runnable.class), anyLong(), anyLong()))
                .thenReturn(bukkitTask);
            LegacyFactionsScheduler scheduler = new LegacyFactionsScheduler();
            AtomicInteger calls = new AtomicInteger();
            FactionsTask task = scheduler.asyncTimer(calls::incrementAndGet, 20L, 40L);

            ArgumentCaptor<Runnable> asyncTimer = ArgumentCaptor.forClass(Runnable.class);
            verify(bukkit.scheduler()).runTaskTimerAsynchronously(eq(plugin), asyncTimer.capture(), eq(20L), eq(40L));
            asyncTimer.getValue().run();
            assertEquals(1, calls.get());
            task.cancel();
            verify(bukkitTask).cancel();

            scheduler.sync(calls::incrementAndGet);
            ArgumentCaptor<Runnable> sync = ArgumentCaptor.forClass(Runnable.class);
            verify(bukkit.scheduler()).runTask(eq(plugin), sync.capture());
            sync.getValue().run();
            assertEquals(2, calls.get());

            scheduler.async(calls::incrementAndGet);
            ArgumentCaptor<Runnable> async = ArgumentCaptor.forClass(Runnable.class);
            verify(bukkit.scheduler()).runTaskAsynchronously(eq(plugin), async.capture());
            async.getValue().run();
            assertEquals(3, calls.get());
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void timersDelegateTimerManagerAndFormatDurations() throws Exception {
        Object oldTimerManager = getStatic(TimerManager.class, "instance");
        int oldCreateCooldown = Config.FACTION_CREATE_COOLDOWN;
        try {
            TimerManager timerManager = mock(TimerManager.class);
            CooldownTimer cooldown = mock(CooldownTimer.class);
            DtrRegenTimer dtr = mock(DtrRegenTimer.class);
            FactionFreezeTimer freeze = mock(FactionFreezeTimer.class);
            FactionRallyTimer rally = mock(FactionRallyTimer.class);
            HomeTimer home = mock(HomeTimer.class);
            when(timerManager.getCooldownTimer()).thenReturn(cooldown);
            when(timerManager.getDtrRegenTimer()).thenReturn(dtr);
            when(timerManager.getFactionFreezeTimer()).thenReturn(freeze);
            when(timerManager.getFactionRallyTimer()).thenReturn(rally);
            when(timerManager.getHomeTimer()).thenReturn(home);
            setStatic(TimerManager.class, "instance", timerManager);
            Config.FACTION_CREATE_COOLDOWN = 45;
            TestPlayer player = new TestPlayer("Player");
            Player bukkitPlayer = player.asPlayer();
            when(cooldown.isActive(bukkitPlayer, "FACTION_CREATE")).thenReturn(true, false);
            when(cooldown.getCooldown(bukkitPlayer, "FACTION_CREATE")).thenReturn(5000L);
            PlayerFaction faction = new PlayerFaction();
            UUID factionId = UUID.randomUUID();
            faction.setId(factionId);
            UUID homePlayerId = UUID.randomUUID();
            when(home.isActive(homePlayerId)).thenReturn(true);
            LegacyFactionsTimers timers = new LegacyFactionsTimers();

            assertTrue(timers.isCreateCooldownActive(bukkitPlayer));
            assertFalse(timers.isCreateCooldownActive(bukkitPlayer));
            assertEquals(5000L, timers.createCooldownRemaining(bukkitPlayer));
            timers.activateCreateCooldown(bukkitPlayer);
            verify(cooldown).activate(bukkitPlayer, "FACTION_CREATE", 45, null);
            assertEquals(StringUtils.formatDurationWords(1234L), timers.formatDurationWords(1234L));

            timers.addDtrRegen(faction, 1.2D);
            verify(dtr).addFaction(faction, 1.2D);
            timers.removeDtrRegen(faction);
            verify(dtr).removeFaction(faction);
            timers.cancelFactionFreeze(factionId);
            verify(freeze).cancel(factionId);
            timers.activateRally(faction);
            verify(rally).activate(faction);
            timers.cancelRally(factionId);
            verify(rally).cancel(factionId);
            assertTrue(timers.isHomeTeleportActive(homePlayerId));
            timers.cancelHomeTeleport(homePlayerId);
            verify(home).cancel(homePlayerId);
        } finally {
            Config.FACTION_CREATE_COOLDOWN = oldCreateCooldown;
            setStatic(TimerManager.class, "instance", oldTimerManager);
        }
    }

    @Test
    void claimsDelegateClaimManagerAndFactionMap() throws Exception {
        Object oldClaimManager = getStatic(ClaimManager.class, "instance");
        try {
            ClaimManager claimManager = mock(ClaimManager.class);
            FactionMap factionMap = mock(FactionMap.class);
            when(claimManager.getFactionMap()).thenReturn(factionMap);
            setStatic(ClaimManager.class, "instance", claimManager);
            PlayerFaction faction = new PlayerFaction();
            TestPlayer player = new TestPlayer("Player");
            LegacyFactionsClaims claims = new LegacyFactionsClaims();

            claims.removeAllClaims(faction);
            claims.removeFromMapUsers(player.asPlayer());
            claims.saveClaims(true);

            verify(claimManager).removeAllClaims(faction, ClaimChangeReason.DISBAND);
            verify(factionMap).removeFromMapUsers(player.asPlayer());
            verify(claimManager).saveClaims(true);
        } finally {
            setStatic(ClaimManager.class, "instance", oldClaimManager);
        }
    }

    @Test
    void scoreboardsDelegateScoreboardManager() throws Exception {
        Object oldScoreboardManager = getStatic(ScoreboardManager.class, "instance");
        try {
            ScoreboardManager scoreboardManager = mock(ScoreboardManager.class);
            setStatic(ScoreboardManager.class, "instance", scoreboardManager);
            LegacyFactionsScoreboards scoreboards = new LegacyFactionsScoreboards();
            List<Player> updateFor = Arrays.asList(mock(Player.class));
            List<Player> toUpdate = Arrays.asList(mock(Player.class), mock(Player.class));

            scoreboards.updateTabRelations(updateFor, toUpdate, false);

            verify(scoreboardManager).updateTabRelations(updateFor, toUpdate, false);
        } finally {
            setStatic(ScoreboardManager.class, "instance", oldScoreboardManager);
        }
    }

    @Test
    void logAndMongoCollectionsDelegateLegacySingleton() throws Exception {
        Object oldLazarus = getStatic(Lazarus.class, "instance");
        try {
            Lazarus plugin = mock(Lazarus.class);
            MongoManager mongoManager = mock(MongoManager.class);
            @SuppressWarnings("unchecked")
            MongoCollection<Document> factions = mock(MongoCollection.class);
            @SuppressWarnings("unchecked")
            MongoCollection<Document> players = mock(MongoCollection.class);
            when(plugin.getMongoManager()).thenReturn(mongoManager);
            when(mongoManager.getFactionsRepo()).thenReturn(factions);
            when(mongoManager.getPlayersRepo()).thenReturn(players);
            setStatic(Lazarus.class, "instance", plugin);
            LegacyFactionsLog log = new LegacyFactionsLog();
            LegacyFactionsMongoCollections collections = new LegacyFactionsMongoCollections();

            log.log("hello");
            verify(plugin).log("hello");
            assertSame(factions, collections.factions());
            assertSame(players, collections.players());
        } finally {
            setStatic(Lazarus.class, "instance", oldLazarus);
        }
    }

    @Test
    void locationsDelegateLocationUtilsWithYawAndPitch() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            World world = mock(World.class);
            when(world.getName()).thenReturn("world");
            when(bukkit.server().getWorld("world")).thenReturn(world);
            LegacyFactionsLocations locations = new LegacyFactionsLocations();
            Location location = new Location(world, 1.5D, 64D, -2.5D, 90F, -10F);

            String encoded = locations.locationToString(location);
            assertEquals("world|1.5|64.0|-2.5|90.0|-10.0", encoded);
            Location decoded = locations.stringToLocation(encoded);
            assertSame(world, decoded.getWorld());
            assertEquals(1.5D, decoded.getX());
            assertEquals(64D, decoded.getY());
            assertEquals(-2.5D, decoded.getZ());
            assertEquals(90F, decoded.getYaw());
            assertEquals(-10F, decoded.getPitch());
        }
    }

    @Test
    void legacyListenersRegisterThreeFactionListenersAndDeathbanWrapper() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            Plugin plugin = mock(Plugin.class);
            LegacyFactionsListeners listeners = new LegacyFactionsListeners(plugin);
            AtomicBoolean called = new AtomicBoolean();
            FactionsDeathbanHandler handler = player -> {
                called.set(true);
                return true;
            };

            listeners.register(handler);
            listeners.register(handler);

            assertEquals(4, bukkit.listeners().size());
            assertTrue(bukkit.listeners().stream().anyMatch(listener -> listener instanceof BlockEventListener));
            assertTrue(bukkit.listeners().stream().anyMatch(listener -> listener instanceof EntityEventListener));
            assertTrue(bukkit.listeners().stream().anyMatch(listener -> listener instanceof PlayerEventListener));
            TestPlayer player = new TestPlayer("Player");
            PlayerDeathbanEvent event = new PlayerDeathbanEvent(player.asPlayer());
            assertTrue(called.get());
            assertTrue(event.isCancelled());
            listeners.unregister();
            listeners.register(handler);
            assertEquals(8, bukkit.listeners().size());
        }
    }

    @Test
    void deathbanListenerOnlyCancelsWhenHandlerReturnsTrue() {
        try(TestBukkitServer bukkit = TestBukkitServer.install()) {
            TestPlayer player = new TestPlayer("Player");
            AtomicBoolean cancel = new AtomicBoolean();
            LegacyFactionsDeathbanListener listener = new LegacyFactionsDeathbanListener(
                ignored -> cancel.get());
            PlayerDeathbanEvent first = new PlayerDeathbanEvent(player.asPlayer());
            listener.onPlayerDeathban(first);
            assertFalse(first.isCancelled());
            cancel.set(true);
            listener.onPlayerDeathban(first);
            assertTrue(first.isCancelled());
        }
    }

    @Test
    void wiringCreatesModulesForJsonAndMongoAndMongoManagerIsNotFacadeSubclass(@TempDir Path tempDir) {
        java.io.File oldDir = Config.FACTIONS_DIR;
        try {
            Config.FACTIONS_DIR = tempDir.toFile();
            Plugin plugin = mock(Plugin.class);
            FactionsModule json = LegacyFactionsWiring.createJsonModule(plugin);
            FactionsModule mongo = LegacyFactionsWiring.createMongoModule(plugin);
            assertEquals("factions", json.name());
            assertEquals("factions", mongo.name());
            assertTrue(tempDir.resolve("factions.json").toFile().exists());
            assertTrue(tempDir.resolve("players.json").toFile().exists());
            assertFalse(FactionsManager.class.isAssignableFrom(MongoFactionsManager.class));
        } finally {
            Config.FACTIONS_DIR = oldDir;
        }
    }

    private static Object getStatic(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static void setStatic(Class<?> type, String name, Object value) throws Exception {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(null, value);
    }
}
