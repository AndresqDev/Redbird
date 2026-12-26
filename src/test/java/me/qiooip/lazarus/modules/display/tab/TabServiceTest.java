package me.qiooip.lazarus.modules.display.tab;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionDisbandEvent;
import me.qiooip.lazarus.factions.event.FactionRenameEvent;
import me.qiooip.lazarus.factions.event.PlayerJoinFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent;
import me.qiooip.lazarus.factions.event.PlayerLeaveFactionEvent.LeaveReason;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.display.support.FakeDisplayClaims;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFactions;
import me.qiooip.lazarus.modules.display.support.FakeDisplayFormatting;
import me.qiooip.lazarus.modules.display.support.FakeDisplayGames;
import me.qiooip.lazarus.modules.display.support.FakeDisplayNms;
import me.qiooip.lazarus.modules.display.support.FakeDisplayProfiles;
import me.qiooip.lazarus.modules.display.support.FakeDisplayScheduler;
import me.qiooip.lazarus.modules.display.support.FakeDisplayServer;
import me.qiooip.lazarus.modules.display.support.FakeDisplayStaff;
import me.qiooip.lazarus.modules.display.support.FakePlayerTab;
import me.qiooip.lazarus.modules.display.support.FakeTabConfig;
import me.qiooip.lazarus.modules.display.support.FakeTabUpdater;
import me.qiooip.lazarus.modules.display.support.RecordingDisplayListeners;
import me.qiooip.lazarus.tab.module.TabModule;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TabServiceTest {

    private FakeTabConfig config;
    private FakeDisplayServer server;
    private FakeDisplayScheduler scheduler;
    private FakeDisplayNms nms;
    private FakeDisplayFactions factions;
    private FakeDisplayClaims claims;
    private FakeDisplayStaff staff;
    private FakeDisplayProfiles profiles;
    private FakeDisplayGames games;
    private RecordingDisplayListeners listeners;
    private TabService service;
    private Player player;

    private static FakeTabConfig baseConfig() {
        FakeTabConfig config = new FakeTabConfig();
        config.sectionData("FACTION_INFO_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 4)
            .putList("NO_FACTION", java.util.Arrays.asList("no1", "no2"))
            .putList("IN_FACTION", java.util.Arrays.asList("dtr", "home"));
        config.sectionData("PLAYER_LIST_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 25)
            .putInt("NUMBER_OF_PLAYERS", 2)
            .putString("FACTION_NAME_COLOR", "§5")
            .putString("PLAYER_COLOR", "§a");
        config.sectionData("NEXT_KOTH_MODULE")
            .putBoolean("ENABLED", true)
            .putInt("START_SLOT", 52)
            .putList("NONE_SCHEDULED", Collections.singletonList("none"))
            .putList("SCHEDULED", Collections.emptyList())
            .putList("RUNNING_KOTH", Collections.emptyList());
        config.lists.put("LEFT", java.util.Arrays.asList("§aHeader", "§7<kills>"));
        return config;
    }

    @BeforeEach
    void setUp() {
        this.config = baseConfig();
        this.server = new FakeDisplayServer();
        this.scheduler = new FakeDisplayScheduler();
        this.nms = new FakeDisplayNms();
        this.factions = new FakeDisplayFactions();
        this.claims = new FakeDisplayClaims();
        this.staff = new FakeDisplayStaff();
        this.profiles = new FakeDisplayProfiles();
        this.games = new FakeDisplayGames();
        this.listeners = new RecordingDisplayListeners();

        this.service = new TabService(this.config, this.server, this.scheduler, this.nms,
            new FakeDisplayFormatting(), this.factions, this.claims, this.staff, this.profiles,
            this.games, this.listeners);

        this.player = mock(Player.class);
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getName()).thenReturn("Alice");
    }

    @Test
    void constructorSchedulesUpdaterSetupAndStartLoadsOnlineThenRegisters() {
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(10L, this.scheduler.delayedTasks.get(0).delayTicks);

        FakePlayerTab tab = new FakePlayerTab(this.player);
        this.nms.tab = tab;
        this.server.online.add(this.player);

        this.service.start();
        this.service.start();

        assertEquals(1, this.nms.tabRequests.size());
        assertSame(tab, this.service.getTab(this.player));
        assertEquals("§aHeader", tab.lines.get(1));
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(1, this.listeners.registered.size());
        assertSame(this.service, this.listeners.registered.get(0));
    }

    @Test
    void loadTabSendsHeaderOnlyForProtocol47AndHandlesFactionsAsynchronously() {
        PlayerFaction faction = mock(PlayerFaction.class);
        when(faction.getName()).thenReturn("Team");
        FactionPlayer member = mock(FactionPlayer.class);
        when(member.getRole()).thenReturn(Role.LEADER);
        when(member.getPlayer()).thenReturn(this.player);
        when(member.getName()).thenReturn("Leader");
        LinkedHashMap<UUID, FactionPlayer> members = new LinkedHashMap<>();
        members.put(UUID.randomUUID(), member);
        when(faction.getMembers()).thenReturn(members);
        when(faction.getOnlinePlayers()).thenReturn(new ArrayList<>(Collections.singletonList(this.player)));
        this.factions.factions.put(this.player, faction);

        FakePlayerTab tab = new FakePlayerTab(this.player);
        this.nms.tab = tab;
        this.nms.clientVersion = 47;

        this.service.loadTab(this.player);

        assertEquals(1, this.nms.headerFooterRequests.size());
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();
        assertEquals("§5Team", tab.lines.get(25));
        assertEquals("§a**Leader", tab.lines.get(26));

        this.nms.headerFooterRequests.clear();
        this.nms.clientVersion = 46;
        this.service.loadTab(this.player);
        assertTrue(this.nms.headerFooterRequests.isEmpty());
    }

    @Test
    void removeTabUnregistersAndUpdatesFactionOnlineTabs() {
        FakePlayerTab tab = new FakePlayerTab(this.player);
        this.nms.tab = tab;
        this.service.loadTab(this.player);

        this.service.removeTab(this.player);

        assertTrue(tab.unregistered);
        assertNull(this.service.getTab(this.player));
    }

    @Test
    void registerTabModuleAndSetUpdaterDelegate() {
        FakeTabUpdater first = new FakeTabUpdater();
        FakeTabUpdater second = new FakeTabUpdater();
        this.service.setUpdater(first);
        this.service.setUpdater(second);
        assertTrue(first.cancelled);
        assertSame(second, this.service.getUpdater());

        TabModule custom = new TabModule(true, 99) {
            @Override
            public void apply(me.qiooip.lazarus.tab.PlayerTab tab) {
            }
        };
        this.service.registerTabModule(custom);
        assertEquals(Collections.singletonList(custom), second.modules);
    }

    @Test
    void playerJoinQuitAndFactionEventsScheduleLegacyTasks() {
        FakePlayerTab tab = new FakePlayerTab(this.player);
        this.nms.tab = tab;
        this.service.start();

        this.scheduler.delayedTasks.clear();
        PlayerJoinEvent join = new PlayerJoinEvent(this.player, "");
        this.service.onPlayerJoin(join);
        assertEquals(1, this.scheduler.delayedTasks.size());
        assertEquals(5L, this.scheduler.delayedTasks.get(0).delayTicks);
        this.scheduler.runDelayed();
        assertSame(tab, this.service.getTab(this.player));

        PlayerLeaveFactionEvent disbandLeave = mock(PlayerLeaveFactionEvent.class);
        when(disbandLeave.getReason()).thenReturn(LeaveReason.DISBAND);
        this.service.onPlayerLeaveFaction(disbandLeave);
        assertEquals(0, this.scheduler.asyncTasks.size());

        PlayerFaction emptyFaction = mock(PlayerFaction.class);
        when(emptyFaction.getOnlinePlayers()).thenReturn(Collections.emptyList());

        FactionRenameEvent rename = mock(FactionRenameEvent.class);
        when(rename.getFaction()).thenReturn(emptyFaction);
        this.service.onFactionRename(rename);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        PlayerJoinFactionEvent joinFaction = mock(PlayerJoinFactionEvent.class);
        when(joinFaction.getFaction()).thenReturn(emptyFaction);
        this.service.onPlayerJoinFaction(joinFaction);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        PlayerLeaveFactionEvent leave = mock(PlayerLeaveFactionEvent.class);
        when(leave.getReason()).thenReturn(LeaveReason.LEAVE);
        when(leave.getFaction()).thenReturn(emptyFaction);
        FactionPlayer fplayer = mock(FactionPlayer.class);
        when(fplayer.getPlayer()).thenReturn(null);
        when(leave.getFactionPlayer()).thenReturn(fplayer);
        this.service.onPlayerLeaveFaction(leave);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        FactionDisbandEvent disband = mock(FactionDisbandEvent.class);
        when(disband.getFaction()).thenReturn(emptyFaction);
        this.service.onFactionDisband(disband);
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAsync();

        PlayerQuitEvent quit = new PlayerQuitEvent(this.player, "");
        this.service.onPlayerQuit(quit);
        this.scheduler.runAsync();
        assertTrue(tab.unregistered);
        assertNull(this.service.getTab(this.player));
    }

    @Test
    void stopUnregistersOnlyOnlineTabsCancelsUpdaterAndClearsMap() {
        Player offline = mock(Player.class);
        when(offline.getUniqueId()).thenReturn(UUID.randomUUID());
        when(offline.getName()).thenReturn("Offline");

        FakeTabUpdater updater = new FakeTabUpdater();
        this.service.setUpdater(updater);
        FakePlayerTab onlineTab = new FakePlayerTab(this.player);
        FakePlayerTab offlineTab = new FakePlayerTab(offline);
        this.nms.tab = offlineTab;
        this.service.loadTab(offline);
        this.nms.tab = onlineTab;
        this.service.loadTab(this.player);
        this.server.online.add(this.player);
        this.service.start();

        this.service.stop();
        this.service.stop();

        assertTrue(updater.cancelled);
        assertTrue(onlineTab.unregistered);
        assertFalse(offlineTab.unregistered);
        assertNull(this.service.getTab(this.player));
        assertNull(this.service.getTab(offline));
        assertEquals(1, this.listeners.unregistered.size());
    }
}
