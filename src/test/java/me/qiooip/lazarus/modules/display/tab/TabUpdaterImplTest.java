package me.qiooip.lazarus.modules.display.tab;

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
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import me.qiooip.lazarus.tab.PlayerTab;
import me.qiooip.lazarus.tab.module.TabModule;
import me.qiooip.lazarus.userdata.Userdata;
import me.qiooip.lazarus.userdata.settings.Settings;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TabUpdaterImplTest {

    private FakeTabConfig config;
    private FakeDisplayServer server;
    private FakeDisplayScheduler scheduler;
    private FakeDisplayFormatting formatting;
    private FakeDisplayFactions factions;
    private FakeDisplayClaims claims;
    private FakeDisplayStaff staff;
    private FakeDisplayProfiles profiles;
    private FakeDisplayGames games;
    private Map<Player, PlayerTab> tabs;
    private TabUpdaterImpl updater;

    private static FakeTabConfig baseConfig(boolean builtInsEnabled) {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("FACTION_INFO_MODULE")
            .putBoolean("ENABLED", builtInsEnabled)
            .putInt("START_SLOT", 4)
            .putList("NO_FACTION", Arrays.asList("no1", "no2"))
            .putList("IN_FACTION", Arrays.asList("<dtr>", "<home>"));
        config.sectionData("NEXT_KOTH_MODULE")
            .putBoolean("ENABLED", builtInsEnabled)
            .putInt("START_SLOT", 52)
            .putList("NONE_SCHEDULED", Collections.emptyList())
            .putList("SCHEDULED", Collections.emptyList())
            .putList("RUNNING_KOTH", Collections.emptyList());
        config.lists.put("LEFT", Arrays.asList("§aHeader", "", "With <location> here",
            "Kills: <kills>", "Deaths: <deaths>", "Lives: <lives>", "Bal: <balance>",
            "Fac: <faction>", "On: <online>", "Off: <no"));
        return config;
    }

    @BeforeEach
    void setUp() {
        this.config = baseConfig(false);
        this.server = new FakeDisplayServer();
        this.scheduler = new FakeDisplayScheduler();
        this.formatting = new FakeDisplayFormatting();
        this.factions = new FakeDisplayFactions();
        this.claims = new FakeDisplayClaims();
        this.staff = new FakeDisplayStaff();
        this.profiles = new FakeDisplayProfiles();
        this.games = new FakeDisplayGames();
        this.tabs = new HashMap<>();

        this.updater = new TabUpdaterImpl(this.tabs::get, this.config, this.server, this.scheduler,
            this.formatting, this.factions, this.claims, this.staff, this.profiles, this.games);
    }

    private Player player(String name) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn(name);
        when(player.getLocation()).thenReturn(new Location(null, 10.5, 64.0, 20.5, 90.0f, 0.0f));
        return player;
    }

    private Userdata userdata(int kills, int deaths, int lives, int balance) {
        Settings settings = new Settings();
        Userdata userdata = new Userdata();
        userdata.setSettings(settings);
        userdata.setKills(kills);
        userdata.setDeaths(deaths);
        userdata.setLives(lives);
        userdata.setBalance(balance);
        return userdata;
    }

    @Test
    void constructorSchedulesSetupAndInitialSetSkipsPlaceholdersAndEmptyLines() {
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(10L, this.scheduler.delayedTasks.get(0).delayTicks);

        FakePlayerTab tab = new FakePlayerTab(mock(Player.class));
        this.updater.initialSet(tab);

        assertEquals(2, tab.lines.size());
        assertEquals("§aHeader", tab.lines.get(1));
        assertEquals("Off: <no", tab.lines.get(10));
    }

    @Test
    void runAppliesModulesAndUpdatesEveryFifthPlayerAndLocationEveryTick() {
        List<Player> players = new ArrayList<>();
        List<FakePlayerTab> tabs = new ArrayList<>();
        for(int i = 0; i < 6; i++) {
            Player player = this.player("P" + i);
            players.add(player);
            FakePlayerTab tab = new FakePlayerTab(player);
            tabs.add(tab);
            this.tabs.put(player, tab);
            this.server.online.add(player);
            this.profiles.userdata.put(player, this.userdata(5, 6, 7, 100));
        }

        Faction faction = mock(Faction.class);
        when(faction.getDisplayName(players.get(0))).thenReturn("§cF");
        this.claims.factions.put(players.get(0), faction);
        for(int i = 1; i < players.size(); i++) {
            Faction other = mock(Faction.class);
            when(other.getDisplayName(players.get(i))).thenReturn("§cF");
            this.claims.factions.put(players.get(i), other);
        }
        this.staff.vanishedAmount = 1;
        this.server.maxPlayers = 100;

        final int[] enabledCalls = new int[1];
        final int[] disabledCalls = new int[1];
        this.updater.registerTabModule(new TabModule(true, 90) {
            @Override
            public void apply(PlayerTab tab) {
                enabledCalls[0]++;
                tab.set(90, "on");
            }
        });
        this.updater.registerTabModule(new TabModule(false, 91) {
            @Override
            public void apply(PlayerTab tab) {
                disabledCalls[0]++;
                tab.set(91, "off");
            }
        });

        this.updater.run();

        FakePlayerTab first = tabs.get(0);
        assertEquals("With  here(10, 20) [W]", first.lines.get(3));
        assertEquals("Kills: 5", first.lines.get(4));
        assertEquals("Deaths: 6", first.lines.get(5));
        assertEquals("Lives: 7", first.lines.get(6));
        assertEquals("Bal: 100", first.lines.get(7));
        assertEquals("Fac: §cF", first.lines.get(8));
        assertEquals("On: 5/100", first.lines.get(9));
        assertEquals("on", first.lines.get(90));
        assertNull(first.lines.get(91));
        assertEquals(2, enabledCalls[0]);
        assertEquals(0, disabledCalls[0]);

        int moduleIndex = first.calls.indexOf("90=on");
        int updateIndex = first.calls.indexOf("4=Kills: 5");
        assertTrue(moduleIndex >= 0 && moduleIndex < updateIndex);
        assertTrue(first.calls.get(first.calls.size() - 1).startsWith("3="));

        for(int i = 1; i < 5; i++) {
            FakePlayerTab tab = tabs.get(i);
            assertEquals(1, tab.lines.size());
            assertTrue(tab.lines.containsKey(3));
            assertEquals("With  here(10, 20) [W]", tab.lines.get(3));
            assertFalse(tab.lines.containsKey(90));
        }

        FakePlayerTab fifth = tabs.get(5);
        assertEquals("Kills: 5", fifth.lines.get(4));
        assertEquals("on", fifth.lines.get(90));
        assertTrue(fifth.calls.get(fifth.calls.size() - 1).startsWith("3="));
    }

    @Test
    void runCatchesExceptionsAroundWholeLoopAndAbortsRemainingPlayers() {
        TabUpdaterImpl local = new TabUpdaterImpl(this.tabs::get, baseConfig(false), this.server,
            this.scheduler, this.formatting, this.factions, this.claims, this.staff, this.profiles,
            this.games);
        Player firstPlayer = this.player("First");
        Player secondPlayer = this.player("Second");
        PlayerTab throwing = mock(PlayerTab.class);
        doThrow(new RuntimeException("boom")).when(throwing).set(anyInt(), anyString());
        FakePlayerTab second = new FakePlayerTab(secondPlayer);
        this.tabs.put(firstPlayer, throwing);
        this.tabs.put(secondPlayer, second);
        this.server.online.add(firstPlayer);
        this.server.online.add(secondPlayer);
        this.profiles.userdata.put(firstPlayer, this.userdata(1, 2, 3, 4));
        this.profiles.userdata.put(secondPlayer, this.userdata(1, 2, 3, 4));

        local.run();

        assertTrue(second.lines.isEmpty());
    }

    @Test
    void setupCreatesSingleTabThreadAndCancelClearsMaps() {
        this.scheduler.runDelayed();

        assertEquals(Collections.singletonList("Tab Thread - %d"), this.scheduler.threadFactoryFormats);
        ScheduledThreadPoolExecutor executor = this.updater.executor();
        ScheduledFuture<?> future = this.updater.future();

        assertNotNull(executor);
        assertNotNull(future);
        assertEquals(1, executor.getCorePoolSize());
        assertTrue(executor.getRemoveOnCancelPolicy());
        assertFalse(future.isCancelled());

        this.updater.cancel();
        assertTrue(future.isCancelled());
        assertTrue(executor.isShutdown());

        FakePlayerTab tab = new FakePlayerTab(mock(Player.class));
        this.updater.initialSet(tab);
        assertTrue(tab.lines.isEmpty());
    }
}
