package me.qiooip.lazarus.modules.sotw.compat;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.compat.lazarus.LegacySotwAttackers;
import me.qiooip.lazarus.compat.lazarus.LegacySotwBroadcasts;
import me.qiooip.lazarus.compat.lazarus.LegacySotwClaims;
import me.qiooip.lazarus.compat.lazarus.LegacySotwItems;
import me.qiooip.lazarus.compat.lazarus.LegacySotwMessages;
import me.qiooip.lazarus.compat.lazarus.LegacySotwPlayers;
import me.qiooip.lazarus.compat.lazarus.LegacySotwScheduler;
import me.qiooip.lazarus.compat.lazarus.LegacySotwScoreboard;
import me.qiooip.lazarus.compat.lazarus.LegacySotwSettings;
import me.qiooip.lazarus.compat.lazarus.LegacySotwSpawns;
import me.qiooip.lazarus.compat.lazarus.LegacySotwTime;
import me.qiooip.lazarus.compat.lazarus.LegacySotwTimers;
import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.claim.ClaimManager;
import me.qiooip.lazarus.modules.sotw.support.TestSotwBukkitServer;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.scoreboard.ScoreboardManager;
import me.qiooip.lazarus.timer.TimerManager;
import me.qiooip.lazarus.timer.scoreboard.SotwTimer;
import me.qiooip.lazarus.utils.nms.NmsUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Statistic;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegacySotwAdaptersTest {

    @Test
    void settingsReadLiveConfigAndWorldSpawns() {
        int oldDefault = Config.SOTW_DEFAULT_TIME;
        boolean oldHide = Config.SOTW_HIDE_PLAYERS;
        boolean oldSpawners = Config.SOTW_SPAWN_MOBS_FROM_SPAWNERS_ONLY;
        Map<Environment, Location> oldSpawns = Config.WORLD_SPAWNS;
        try {
            Location spawn = mock(Location.class);
            Config.SOTW_DEFAULT_TIME = 7;
            Config.SOTW_HIDE_PLAYERS = false;
            Config.SOTW_SPAWN_MOBS_FROM_SPAWNERS_ONLY = false;
            Config.WORLD_SPAWNS = new EnumMap<>(Environment.class);
            Config.WORLD_SPAWNS.put(Environment.NORMAL, spawn);
            LegacySotwSettings settings = new LegacySotwSettings();

            assertEquals(7, settings.defaultTimeMinutes());
            assertFalse(settings.hidePlayersDefault());
            assertFalse(settings.spawnMobsFromSpawnersOnly());
            assertSame(spawn, settings.worldSpawn(Environment.NORMAL));
            assertNull(settings.worldSpawn(Environment.NETHER));

            Config.SOTW_DEFAULT_TIME = 9;
            Config.SOTW_HIDE_PLAYERS = true;
            Config.SOTW_SPAWN_MOBS_FROM_SPAWNERS_ONLY = true;
            assertEquals(9, settings.defaultTimeMinutes());
            assertTrue(settings.hidePlayersDefault());
            assertTrue(settings.spawnMobsFromSpawnersOnly());
        } finally {
            Config.SOTW_DEFAULT_TIME = oldDefault;
            Config.SOTW_HIDE_PLAYERS = oldHide;
            Config.SOTW_SPAWN_MOBS_FROM_SPAWNERS_ONLY = oldSpawners;
            Config.WORLD_SPAWNS = oldSpawns;
        }
    }

    @Test
    void messagesReadLiveLanguageFieldsAndLists() {
        String oldPrefix = Language.PREFIX;
        String oldKitPrefix = Language.KIT_PREFIX;
        String oldStarted = Language.SOTW_STARTED;
        String oldEnded = Language.SOTW_ENDED;
        String oldNotRunning = Language.SOTW_NOT_RUNNING;
        String oldAlreadyRunning = Language.SOTW_ALREADY_RUNNING;
        String oldEnabled = Language.SOTW_ENABLED;
        String oldAlreadyEnabled = Language.SOTW_ALREADY_ENABLED;
        String oldVoidFix = Language.SOTW_VOID_FIX;
        String oldTimeStatus = Language.SOTW_TIME_STATUS;
        String oldHideOn = Language.SOTW_HIDE_PLAYERS_ENABLED;
        String oldHideOff = Language.SOTW_HIDE_PLAYERS_DISABLED;
        List<String> oldAdmin = Language.SOTW_ADMIN_COMMAND_USAGE;
        List<String> oldPlayer = Language.SOTW_PLAYER_COMMAND_USAGE;
        String oldNoPermission = Language.COMMANDS_NO_PERMISSION;
        String oldPlayersOnly = Language.COMMANDS_FOR_PLAYERS_ONLY;
        String oldInvalidDuration = Language.COMMANDS_INVALID_DURATION;
        try {
            Language.PREFIX = "LP";
            Language.KIT_PREFIX = "LK";
            Language.SOTW_STARTED = "started";
            Language.SOTW_ENDED = "ended";
            Language.SOTW_NOT_RUNNING = "not-running";
            Language.SOTW_ALREADY_RUNNING = "already-running";
            Language.SOTW_ENABLED = "enabled";
            Language.SOTW_ALREADY_ENABLED = "already-enabled";
            Language.SOTW_VOID_FIX = "void-fix";
            Language.SOTW_TIME_STATUS = "time <time>";
            Language.SOTW_HIDE_PLAYERS_ENABLED = "hide-on";
            Language.SOTW_HIDE_PLAYERS_DISABLED = "hide-off";
            Language.SOTW_ADMIN_COMMAND_USAGE = Arrays.asList("admin1", "admin2");
            Language.SOTW_PLAYER_COMMAND_USAGE = Arrays.asList("player1");
            Language.COMMANDS_NO_PERMISSION = "no-perm";
            Language.COMMANDS_FOR_PLAYERS_ONLY = "players-only";
            Language.COMMANDS_INVALID_DURATION = "invalid-duration";
            LegacySotwMessages messages = new LegacySotwMessages();

            assertEquals("LP", messages.prefix());
            assertEquals("LK", messages.kitPrefix());
            assertEquals("started", messages.started());
            assertEquals("ended", messages.ended());
            assertEquals("not-running", messages.notRunning());
            assertEquals("already-running", messages.alreadyRunning());
            assertEquals("enabled", messages.enabled());
            assertEquals("already-enabled", messages.alreadyEnabled());
            assertEquals("void-fix", messages.voidFix());
            assertEquals("time <time>", messages.timeStatus());
            assertEquals("hide-on", messages.hidePlayersEnabled());
            assertEquals("hide-off", messages.hidePlayersDisabled());
            assertEquals(Arrays.asList("admin1", "admin2"), messages.adminUsage());
            assertEquals(Arrays.asList("player1"), messages.playerUsage());
            assertEquals("no-perm", messages.noPermission());
            assertEquals("players-only", messages.forPlayersOnly());
            assertEquals("invalid-duration", messages.invalidDuration());

            Language.SOTW_STARTED = "changed";
            Language.SOTW_ADMIN_COMMAND_USAGE = Arrays.asList("changed-admin");
            assertEquals("changed", messages.started());
            assertEquals(Arrays.asList("changed-admin"), messages.adminUsage());
        } finally {
            Language.PREFIX = oldPrefix;
            Language.KIT_PREFIX = oldKitPrefix;
            Language.SOTW_STARTED = oldStarted;
            Language.SOTW_ENDED = oldEnded;
            Language.SOTW_NOT_RUNNING = oldNotRunning;
            Language.SOTW_ALREADY_RUNNING = oldAlreadyRunning;
            Language.SOTW_ENABLED = oldEnabled;
            Language.SOTW_ALREADY_ENABLED = oldAlreadyEnabled;
            Language.SOTW_VOID_FIX = oldVoidFix;
            Language.SOTW_TIME_STATUS = oldTimeStatus;
            Language.SOTW_HIDE_PLAYERS_ENABLED = oldHideOn;
            Language.SOTW_HIDE_PLAYERS_DISABLED = oldHideOff;
            Language.SOTW_ADMIN_COMMAND_USAGE = oldAdmin;
            Language.SOTW_PLAYER_COMMAND_USAGE = oldPlayer;
            Language.COMMANDS_NO_PERMISSION = oldNoPermission;
            Language.COMMANDS_FOR_PLAYERS_ONLY = oldPlayersOnly;
            Language.COMMANDS_INVALID_DURATION = oldInvalidDuration;
        }
    }

    @Test
    void timersDelegateToSotwTimerSingleton() throws Exception {
        Field field = TimerManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            TimerManager manager = mock(TimerManager.class);
            SotwTimer timer = mock(SotwTimer.class);
            when(manager.getSotwTimer()).thenReturn(timer);
            when(timer.isActive()).thenReturn(true, false);
            when(timer.getDynamicTimeLeft()).thenReturn("value");
            field.set(null, manager);
            LegacySotwTimers timers = new LegacySotwTimers();

            assertTrue(timers.isActive());
            assertFalse(timers.isActive());
            timers.activate(42);
            timers.cancel();
            assertEquals("value", timers.dynamicTimeLeft());

            verify(timer, times(2)).isActive();
            verify(timer).activate(42);
            verify(timer).cancel();
            verify(timer).getDynamicTimeLeft();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void claimsCompareIdentityAndReadSafezone() throws Exception {
        Field field = ClaimManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ClaimManager manager = mock(ClaimManager.class);
            Faction firstFaction = mock(Faction.class);
            Faction secondFaction = mock(Faction.class);
            Location from = mock(Location.class);
            Location to = mock(Location.class);
            Location safe = mock(Location.class);
            when(manager.getFactionAt(from)).thenReturn(firstFaction);
            when(manager.getFactionAt(to)).thenReturn(firstFaction);
            when(manager.getFactionAt(safe)).thenReturn(secondFaction);
            when(secondFaction.isSafezone()).thenReturn(true, false);
            field.set(null, manager);
            LegacySotwClaims claims = new LegacySotwClaims();

            assertTrue(claims.isSameFaction(from, to));
            when(manager.getFactionAt(to)).thenReturn(secondFaction);
            assertFalse(claims.isSameFaction(from, to));
            assertTrue(claims.isSafezone(safe));
            assertFalse(claims.isSafezone(safe));

            verify(manager, times(2)).getFactionAt(from);
            verify(manager, times(2)).getFactionAt(to);
            verify(manager, times(2)).getFactionAt(safe);
            verify(secondFaction, times(2)).isSafezone();
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void playersDelegateOnlineVanishHideAndShow() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestSotwBukkitServer server = TestSotwBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            VanishApi vanish = mock(VanishApi.class);
            Player viewer = mock(Player.class);
            Player target = mock(Player.class);
            Player vanished = mock(Player.class);
            when(plugin.getVanishManager()).thenReturn(vanish);
            when(vanish.isVanished(vanished)).thenReturn(true, false);
            field.set(null, plugin);
            server.online.addAll(Arrays.asList(viewer, target));
            LegacySotwPlayers players = new LegacySotwPlayers();

            assertSame(server.online, players.onlinePlayers());
            assertTrue(players.isVanished(vanished));
            assertFalse(players.isVanished(vanished));
            players.hide(viewer, target);
            players.show(viewer, target);

            verify(viewer).hidePlayer(target);
            verify(viewer).showPlayer(target);
            verify(vanish, times(2)).isVanished(vanished);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void scoreboardDelegatesAllAndPlayerUpdates() throws Exception {
        Field field = ScoreboardManager.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestSotwBukkitServer server = TestSotwBukkitServer.install()) {
            ScoreboardManager manager = mock(ScoreboardManager.class);
            Player player = mock(Player.class);
            server.online.add(player);
            field.set(null, manager);
            LegacySotwScoreboard scoreboard = new LegacySotwScoreboard();

            scoreboard.updateAll();
            scoreboard.update(player);

            verify(manager).updateTabRelations(server.online, false);
            verify(manager).updateTabRelations(player, false);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void broadcastsSendToConsoleAndOnlinePlayers() {
        try(TestSotwBukkitServer server = TestSotwBukkitServer.install()) {
            Player first = mock(Player.class);
            Player second = mock(Player.class);
            server.online.addAll(Arrays.asList(first, second));
            LegacySotwBroadcasts broadcasts = new LegacySotwBroadcasts();

            broadcasts.broadcast("hello");
            broadcasts.broadcast("");

            assertEquals(Arrays.asList("hello"), server.consoleMessages);
            verify(first).sendMessage("hello");
            verify(second).sendMessage("hello");
            verify(first, times(1)).sendMessage(anyString());
        }
    }

    @Test
    void itemsDelegateNmsAndItemUtils() throws Exception {
        Field field = NmsUtils.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            NmsUtils nms = mock(NmsUtils.class);
            Player player = mock(Player.class);
            Block block = mock(Block.class);
            ItemStack tool = mock(ItemStack.class);
            List<ItemStack> drops = new ArrayList<>();
            when(nms.getBlockDrops(tool, block)).thenReturn(drops);
            when(tool.containsEnchantment(Enchantment.SILK_TOUCH)).thenReturn(true, false);
            field.set(null, nms);
            LegacySotwItems items = new LegacySotwItems();

            items.damageItemInHand(player);
            assertSame(drops, items.blockDrops(tool, block));
            items.increaseMineBlockStatistic(player, Material.DIAMOND_ORE);
            assertTrue(items.hasEnchantment(tool, Enchantment.SILK_TOUCH));
            assertFalse(items.hasEnchantment(tool, Enchantment.SILK_TOUCH));
            assertFalse(items.hasEnchantment(null, Enchantment.SILK_TOUCH));
            assertTrue(items.isOre(Material.DIAMOND_ORE));
            assertTrue(items.isOre(Material.COAL_ORE));
            assertFalse(items.isOre(Material.STONE));

            verify(nms).damageItemInHand(player);
            verify(nms).getBlockDrops(tool, block);
            verify(nms).increaseStatistic(player, Statistic.MINE_BLOCK, Material.DIAMOND_ORE);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void schedulerRunsTaskAsynchronouslyWithPlugin() throws Exception {
        Field field = Lazarus.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try(TestSotwBukkitServer server = TestSotwBukkitServer.install()) {
            Lazarus plugin = mock(Lazarus.class);
            field.set(null, plugin);
            List<Runnable> scheduled = new ArrayList<>();
            doAnswer(invocation -> {
                scheduled.add(invocation.getArgument(1));
                return null;
            }).when(server.scheduler()).runTaskAsynchronously(any(Plugin.class), any(Runnable.class));
            boolean[] ran = new boolean[1];
            LegacySotwScheduler scheduler = new LegacySotwScheduler();

            scheduler.runAsync(() -> ran[0] = true);

            assertEquals(1, scheduled.size());
            verify(server.scheduler()).runTaskAsynchronously(eq(plugin), any(Runnable.class));
            assertFalse(ran[0]);
            scheduled.get(0).run();
            assertTrue(ran[0]);
        } finally {
            field.set(null, old);
        }
    }

    @Test
    void attackersSpawnsAndTimeDelegateToLegacyUtilities() {
        Player attacker = mock(Player.class);
        Entity victim = mock(Entity.class);
        LegacySotwAttackers attackers = new LegacySotwAttackers();
        EntityDamageByEntityEvent direct = new EntityDamageByEntityEvent(attacker, victim,
            DamageCause.ENTITY_ATTACK, 1.0D);
        EntityDamageByEntityEvent indirect = new EntityDamageByEntityEvent(victim, attacker,
            DamageCause.ENTITY_ATTACK, 1.0D);
        assertSame(attacker, attackers.getAttacker(direct));
        assertNull(attackers.getAttacker(indirect));

        LegacySotwSpawns spawns = new LegacySotwSpawns();
        assertTrue(spawns.isAllowedSpawnReason(SpawnReason.SPAWNER));
        assertTrue(spawns.isAllowedSpawnReason(SpawnReason.EGG));
        assertTrue(spawns.isAllowedSpawnReason(SpawnReason.CUSTOM));
        assertFalse(spawns.isAllowedSpawnReason(SpawnReason.NATURAL));

        LegacySotwTime time = new LegacySotwTime();
        assertEquals(0, time.parseSeconds("0"));
        assertEquals(0, time.parseSeconds("0s"));
        assertEquals(-1, time.parseSeconds("bad"));
        assertEquals(5, time.parseSeconds("-5"));
        assertEquals(90, time.parseSeconds("1m30s"));
        assertEquals("00:01:30", time.formatTime(90));
        assertEquals("01:00:00", time.formatTime(3600));
        assertEquals("00:00:00", time.formatTime(0));
    }
}
