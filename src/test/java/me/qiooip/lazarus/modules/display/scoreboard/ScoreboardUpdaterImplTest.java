package me.qiooip.lazarus.modules.display.scoreboard;

import me.qiooip.lazarus.factions.Faction;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayClaims;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakeDisplayProfiles;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakePlayerScoreboard;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardAbilities;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardLookup;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardPvpClass;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardSettings;
import me.qiooip.lazarus.modules.display.support.FakeScoreboardTimers;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ScoreboardUpdaterImplTest {

    private FakeScoreboardLookup lookup;
    private FakeScoreboardSettings settings;
    private FakeDisplayServer server;
    private FakeDisplayProfiles profiles;
    private FakeDisplayClaims claims;
    private FakeDisplayGames games;
    private FakeScoreboardTimers timers;
    private FakeDisplayFactions factions;
    private FakeScoreboardPvpClass pvpClass;
    private FakeScoreboardAbilities abilities;
    private FakeDisplayFormatting formatting;
    private FakeDisplayStaff staff;
    private FakeDisplayScheduler scheduler;
    private ScoreboardUpdaterImpl updater;

    @BeforeEach
    void setUp() {
        this.lookup = new FakeScoreboardLookup();
        this.settings = new FakeScoreboardSettings();
        this.server = new FakeDisplayServer();
        this.profiles = new FakeDisplayProfiles();
        this.claims = new FakeDisplayClaims();
        this.games = new FakeDisplayGames();
        this.timers = new FakeScoreboardTimers();
        this.factions = new FakeDisplayFactions();
        this.pvpClass = new FakeScoreboardPvpClass();
        this.abilities = new FakeScoreboardAbilities();
        this.formatting = new FakeDisplayFormatting();
        this.staff = new FakeDisplayStaff();
        this.scheduler = new FakeDisplayScheduler();

        this.updater = new ScoreboardUpdaterImpl(this.lookup, this.settings, this.server,
            this.profiles, this.claims, this.games, this.timers, this.factions, this.pvpClass,
            this.abilities, this.formatting, this.staff, this.scheduler);
    }

    private Player player(String name) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn(name);
        when(player.getGameMode()).thenReturn(GameMode.SURVIVAL);
        return player;
    }

    private Userdata userdata(boolean scoreboardEnabled) {
        Settings settings = new Settings();
        settings.setScoreboard(scoreboardEnabled);
        Userdata userdata = new Userdata();
        userdata.setSettings(settings);
        return userdata;
    }

    @Test
    void constructorSchedulesSetupAfterTenTicksAndSetupCreatesExecutorAndTask() {
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(10L, this.scheduler.delayedTasks.get(0).delayTicks);

        this.scheduler.runDelayed();

        assertEquals(1, this.scheduler.threadFactoryFormats.size());
        assertEquals("Scoreboard Thread - %d", this.scheduler.threadFactoryFormats.get(0));

        ScheduledThreadPoolExecutor executor = this.updater.executor();
        ScheduledFuture<?> future = this.updater.future();

        assertNotNull(executor);
        assertNotNull(future);
        assertEquals(2, executor.getCorePoolSize());
        assertTrue(executor.getRemoveOnCancelPolicy());
        assertFalse(future.isCancelled());

        this.updater.cancel();
        assertTrue(future.isCancelled());
        assertTrue(executor.isShutdown());
    }

    @Test
    void runSkipsMissingScoreboardMissingUserdataAndDisabledScoreboard() {
        Player noScoreboard = this.player("NoScore");
        Player noUserdata = this.player("NoUser");
        Player disabled = this.player("Disabled");
        FakePlayerScoreboard noUserBoard = new FakePlayerScoreboard();
        FakePlayerScoreboard disabledBoard = new FakePlayerScoreboard();

        this.lookup.scoreboards.put(noUserdata, noUserBoard);
        this.lookup.scoreboards.put(disabled, disabledBoard);
        this.profiles.userdata.put(disabled, this.userdata(false));
        this.server.online.add(noScoreboard);
        this.server.online.add(noUserdata);
        this.server.online.add(disabled);

        this.updater.run();

        assertTrue(noUserBoard.calls.contains("clear"));
        assertFalse(noUserBoard.update);
        assertTrue(disabledBoard.calls.contains("clear"));
        assertTrue(disabledBoard.update);
        assertTrue(disabledBoard.lines.isEmpty());
    }

    @Test
    void runAppliesSectionsInLegacyOrderAndFooter() {
        Player player = this.player("Alice");
        FakePlayerScoreboard board = new FakePlayerScoreboard();
        this.lookup.scoreboards.put(player, board);
        this.profiles.userdata.put(player, this.userdata(true));
        this.server.online.add(player);

        Faction factionAt = mock(Faction.class);
        when(factionAt.getDisplayName(player)).thenReturn("§cClaim");
        this.claims.factions.put(player, factionAt);

        this.settings.claimPlaceholder = "§cClaim: ";
        this.settings.conquestPlaceholder = "§5Conquest";
        this.settings.conquestFactionFormat = "§b<faction>§7: §c";
        this.settings.kingTitlePlaceholder = "§6King";
        this.settings.dtcPlaceholder = "§cDTC: ";
        this.settings.kothPlaceholder = "<kothName>§7: §c";
        this.settings.enderDragonPlaceholder = "§6Dragon: ";
        this.settings.rebootPlaceholder = "§4Reboot: ";
        this.settings.abilitiesTitlePlaceholder = "§9Abilities";
        this.settings.abilitiesGlobalCooldownPlaceholder = "§cGlobal: ";
        this.settings.factionFocusTitlePlaceholder = "§6§l<focusedFaction>";

        this.games.rebootActive = true;
        this.games.rebootEntry = "5s";

        FakeDisplayGames.FakeConquestView conquest = new FakeDisplayGames.FakeConquestView();
        LinkedHashMap<PlayerFaction, Integer> points = new LinkedHashMap<>();
        for(int i = 1; i <= 4; i++) {
            PlayerFaction pointFaction = mock(PlayerFaction.class);
            when(pointFaction.getName()).thenReturn("F" + i);
            points.put(pointFaction, i * 10);
        }
        conquest.points.putAll(points);
        this.games.conquest = conquest;

        this.games.kingActive = true;
        this.games.kingName = "TheKing";
        this.games.kingTimeLasted = "2m";
        this.games.kingWorld = "world";
        this.games.kingLocation = "10, 20";
        this.games.dtcActive = true;
        this.games.dtcBreaks = 7;
        FakeDisplayGames.FakeRunningKothView koth = new FakeDisplayGames.FakeRunningKothView();
        koth.coloredName = "§eKoth";
        koth.scoreboardEntry = "3m";
        this.games.runningKoths.add(koth);
        this.games.dragonActive = true;
        this.games.dragonEntry = "35%";

        this.timers.addEntry(player, "&eTimer: ", "5s");

        PlayerFaction playerFaction = mock(PlayerFaction.class);
        PlayerFaction focused = mock(PlayerFaction.class);
        when(focused.getName()).thenReturn("Focused");
        when(focused.getDtrString()).thenReturn("§a2.0✦");
        when(focused.getHomeString()).thenReturn("1, 2");
        when(focused.getOnlineMemberCount()).thenReturn(4);
        when(playerFaction.getFocusedFaction()).thenReturn(UUID.randomUUID());
        when(playerFaction.getFocusedAsFaction()).thenReturn(focused);
        Location rally = new Location(null, 10.0, 64.0, 20.0);
        when(playerFaction.getRallyLocation()).thenReturn(rally);
        this.factions.factions.put(player, playerFaction);

        this.abilities.active = true;
        this.abilities.timeLeft = "8s";
        Map<String, String> activeAbilities = new LinkedHashMap<>();
        activeAbilities.put("&9Ability: ", "3s");
        this.abilities.abilities = activeAbilities;

        this.settings.kitmapModeEnabled = false;

        this.updater.run();

        assertTrue(board.calls.contains("clear"));
        assertTrue(board.calls.contains("add:§cClaim: =§cClaim"));
        assertTrue(board.lines.containsKey("§cClaim: "));
        assertTrue(board.lines.containsKey("§5Conquest"));
        assertTrue(board.calls.stream().anyMatch(call -> call.startsWith("conquest: redo")));
        assertTrue(board.conquests.contains(" redo|&a&b&1&r|  blueo"));
        assertTrue(board.calls.stream().anyMatch(call -> call.contains("§bF1§7: §c=10")));
        assertTrue(board.calls.stream().anyMatch(call -> call.contains("§bF3§7: §c=30")));
        assertTrue(board.calls.stream().noneMatch(call -> call.contains("F4")));
        assertTrue(board.lines.containsKey("§6King"));
        assertTrue(board.lines.containsKey("§cDTC: "));
        assertTrue(board.lines.containsKey("§eKoth§7: §c"));
        assertTrue(board.lines.containsKey("§6Dragon: "));
        assertTrue(board.calls.contains("add:&eTimer: =5s"));
        assertTrue(board.lines.containsKey("&9Ability: "));
        assertSame(player, this.pvpClass.players.get(0));
        assertSame(board, this.pvpClass.scoreboards.get(0));
        assertTrue(this.timers.customTimerCalls.contains(board));
        assertTrue(board.calls.contains("footer"));
        assertTrue(board.calls.contains("setUpdate:true"));
        assertTrue(board.update);
        int footerIndex = board.calls.indexOf("footer");
        int setUpdateIndex = board.calls.indexOf("setUpdate:true");
        int updateIndex = board.calls.indexOf("update");
        assertTrue(footerIndex < setUpdateIndex);
        assertTrue(setUpdateIndex < updateIndex);
        assertEquals("5s", board.lines.get("§4Reboot: "));
    }

    @Test
    void kitmapBranchAddsStatsKillstreakConditionallyClaimAndPurpleLine() {
        Player player = this.player("Alice");
        FakePlayerScoreboard board = new FakePlayerScoreboard();
        this.lookup.scoreboards.put(player, board);
        Userdata userdata = this.userdata(true);
        userdata.setKills(3);
        userdata.setDeaths(2);
        userdata.setBalance(100);
        userdata.setKillstreak(4);
        this.profiles.userdata.put(player, userdata);
        this.server.online.add(player);
        this.settings.kitmapModeEnabled = true;
        Faction faction = mock(Faction.class);
        when(faction.getDisplayName(player)).thenReturn("ClaimName");
        this.claims.factions.put(player, faction);

        this.updater.run();

        assertTrue(board.calls.contains("add:§4Info="));
        assertTrue(board.calls.contains("add:§cKills: =3"));
        assertTrue(board.calls.contains("add:§cDeaths: =2"));
        assertTrue(board.calls.contains("add:§cBalance: =100"));
        assertTrue(board.calls.contains("add:§cKS: =4"));
        assertTrue(board.calls.contains("empty:" + ChatColor.DARK_RED.name()));
        assertTrue(board.calls.contains("add:§cClaim: =ClaimName"));
        assertTrue(board.calls.contains("line:" + ChatColor.DARK_PURPLE.name()));

        board.calls.clear();
        userdata.setKillstreak(0);
        this.settings.kitmapModeEnabled = true;
        this.settings.claimPlaceholder = "";
        this.updater.run();
        assertFalse(board.calls.contains("add:§cKS: =0"));
        assertFalse(board.calls.contains("empty:" + ChatColor.DARK_RED.name()));
        assertTrue(board.calls.contains("line:" + ChatColor.DARK_PURPLE.name()));
    }

    @Test
    void staffAndVanishPlaceholdersFollowLegacyBranches() {
        Player player = this.player("Alice");
        FakePlayerScoreboard board = new FakePlayerScoreboard();
        this.lookup.scoreboards.put(player, board);
        this.profiles.userdata.put(player, this.userdata(true));
        this.server.online.add(player);
        this.staff.staffMode.add(player);
        this.staff.vanished.add(player);
        this.staff.staffChat.add(player);
        when(player.getGameMode()).thenReturn(GameMode.CREATIVE);

        this.updater.run();

        assertTrue(board.calls.contains("add:§eStaff="));
        assertTrue(board.calls.contains("add:§9Vis: =§aVanished"));
        assertTrue(board.calls.contains("add:§9Chat: =§aStaffChat"));
        assertTrue(board.calls.contains("add:§9Game: =§aCreative"));
        assertTrue(board.calls.contains("add:§9Online: =1"));
        assertTrue(board.calls.contains("line:" + ChatColor.DARK_AQUA.name()));

        board.calls.clear();
        this.staff.staffMode.remove(player);
        this.staff.vanished.add(player);
        this.updater.run();

        assertTrue(board.calls.contains("add:§eVanish="));
        assertTrue(board.calls.contains("add:§9Vis: =§aVanished"));
        assertTrue(board.calls.contains("line:" + ChatColor.DARK_AQUA.name()));
        assertFalse(board.calls.contains("add:§eStaff="));
    }

    @Test
    void exceptionAbortsRemainingPlayersInTickAndIsCaughtOutsideLoop() {
        Player first = this.player("First");
        Player second = this.player("Second");
        FakePlayerScoreboard firstBoard = new FakePlayerScoreboard();
        firstBoard.failOnClear = new RuntimeException("boom");
        FakePlayerScoreboard secondBoard = new FakePlayerScoreboard();
        this.lookup.scoreboards.put(first, firstBoard);
        this.lookup.scoreboards.put(second, secondBoard);
        this.profiles.userdata.put(first, this.userdata(true));
        this.profiles.userdata.put(second, this.userdata(true));
        this.server.online.add(first);
        this.server.online.add(second);

        this.updater.run();

        assertTrue(firstBoard.calls.contains("clear"));
        assertTrue(secondBoard.calls.isEmpty());
    }

    @Test
    void capturedPlaceholderFunctionsDoNotChangeAfterConstruction() {
        this.settings.conquestFactionFormat = "§b<faction>§7: §c";
        ScoreboardUpdaterImpl captured = new ScoreboardUpdaterImpl(this.lookup, this.settings, this.server,
            this.profiles, this.claims, this.games, this.timers, this.factions, this.pvpClass,
            this.abilities, this.formatting, this.staff, this.scheduler);
        this.settings.conquestFactionFormat = "CHANGED<faction>";

        Player player = this.player("Alice");
        FakePlayerScoreboard board = new FakePlayerScoreboard();
        this.lookup.scoreboards.put(player, board);
        this.profiles.userdata.put(player, this.userdata(true));
        this.server.online.add(player);
        FakeDisplayGames.FakeConquestView conquest = new FakeDisplayGames.FakeConquestView();
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getName()).thenReturn("Team");
        conquest.points.put(faction, 1);
        this.games.conquest = conquest;

        captured.run();

        assertTrue(board.calls.stream().anyMatch(call -> call.contains("§bTeam§7: §c=1")));
        assertTrue(board.calls.stream().noneMatch(call -> call.contains("CHANGED")));
    }
}
