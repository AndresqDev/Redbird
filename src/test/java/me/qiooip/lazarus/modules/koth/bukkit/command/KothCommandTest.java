package me.qiooip.lazarus.modules.koth.bukkit.command;

import me.qiooip.lazarus.games.Capzone;
import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.koth.api.KothApi;
import me.qiooip.lazarus.modules.koth.api.KothMessage;
import me.qiooip.lazarus.modules.koth.api.KothSelectionArea;
import me.qiooip.lazarus.modules.koth.support.FakeKothBroadcasts;
import me.qiooip.lazarus.modules.koth.support.FakeKothFormatter;
import me.qiooip.lazarus.modules.koth.support.FakeKothMessages;
import me.qiooip.lazarus.modules.koth.support.FakeKothScheduler;
import me.qiooip.lazarus.modules.koth.support.FakeKothSelection;
import me.qiooip.lazarus.modules.koth.support.FakeKothSettings;
import me.qiooip.lazarus.modules.koth.support.TestConsoleSender;
import me.qiooip.lazarus.modules.koth.support.TestKothPlayer;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KothCommandTest {

    private KothApi api;
    private FakeKothMessages messages;
    private FakeKothBroadcasts broadcasts;
    private FakeKothSettings settings;
    private FakeKothFormatter formatter;
    private FakeKothSelection selection;
    private FakeKothScheduler scheduler;
    private KothCommandExecutor executor;
    private TestKothPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(KothApi.class);
        this.messages = new FakeKothMessages();
        this.broadcasts = new FakeKothBroadcasts();
        this.settings = new FakeKothSettings();
        this.formatter = new FakeKothFormatter();
        this.selection = new FakeKothSelection();
        this.scheduler = new FakeKothScheduler();
        this.executor = new KothCommandExecutor(this.api, this.messages, this.broadcasts, this.settings,
            this.formatter, this.selection, this.scheduler);
        this.player = new TestKothPlayer("Player");
    }

    private boolean execute(CommandSender sender, String... args) {
        return this.executor.execute(sender, "koth", args);
    }

    private KothData koth(String name) {
        KothData koth = mock(KothData.class);
        when(koth.getName()).thenReturn(name);
        when(koth.getCaptime()).thenReturn(300);
        when(koth.getFactionPoints()).thenReturn(20);
        return koth;
    }

    private RunningKoth running(KothData koth) {
        RunningKoth running = mock(RunningKoth.class);
        Capzone capzone = mock(Capzone.class);
        when(running.getKothData()).thenReturn(koth);
        when(running.getCapzone()).thenReturn(capzone);
        return running;
    }

    @Test
    void usageUsesAdminPermissionAndReadsUsageListsLive() {
        this.execute(this.player.asPlayer());

        assertEquals(Collections.singletonList("PLAYER_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.messages.playerUsage = Collections.singletonList("LIVE_PLAYER");
        this.execute(this.player.asPlayer());
        assertEquals(Collections.singletonList("LIVE_PLAYER"), this.player.messages());

        this.player.clearMessages();
        this.player.permission("lazarus.koth.admin");
        this.messages.adminUsage = new java.util.ArrayList<>(Arrays.asList("A1", "A2"));
        this.execute(this.player.asPlayer());
        assertEquals(Arrays.asList("A1", "A2"), this.player.messages());
        verify(this.api, never()).listKoths(any());
    }

    @Test
    void unknownSubcommandUsesCapturedPrefixAndLiveMessage() {
        this.messages.kothPrefix = "LIVE";
        this.messages.put(KothMessage.COMMANDS_COMMAND_NOT_FOUND, "MISSING <command>");

        this.execute(this.player.asPlayer(), "bogus");

        assertEquals(Collections.singletonList("PMISSING bogus"), this.player.messages());
    }

    @Test
    void permissionsAreEnforcedPerSubcommandWithCapturedPrefix() {
        this.messages.kothPrefix = "LIVE";
        String[] denied = {"area", "create", "new", "delete", "remove", "end", "factionpoints",
            "settime", "start", "startingtime", "stopall", "stop", "teleport", "tp"};
        for(String subcommand : denied) {
            this.player.clearMessages();
            this.execute(this.player.asPlayer(), subcommand);
            assertEquals(Collections.singletonList("PNO_PERMISSION"), this.player.messages(),
                "subcommand " + subcommand);
        }
        verify(this.api, never()).getKoth(anyString());
    }

    @Test
    void consoleChecksPlayersOnlyBeforePermissionAndNonPlayerCommandsCheckPermission() {
        TestConsoleSender console = new TestConsoleSender();

        for(String subcommand : new String[]{"area", "create", "new", "loot", "teleport", "tp"}) {
            console.clearMessages();
            this.execute(console, subcommand);
            assertEquals(Collections.singletonList("PFOR_PLAYERS_ONLY"), console.getMessages(),
                "subcommand " + subcommand);
        }

        console.clearMessages();
        this.execute(console, "delete");
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.getMessages());

        console.clearMessages();
        this.execute(console, "list");
        assertEquals(1, this.scheduler.asyncTasks.size());
        this.scheduler.runAllAsync();
        verify(this.api).listKoths(console);
        assertTrue(console.getMessages().isEmpty());
    }

    @Test
    void tabCompletionFiltersByPrefixAndPermissionAndReturnsNullForMultipleArguments() {
        Player sender = this.player.asPlayer();

        assertEquals(Arrays.asList("list", "loot"), this.executor.tabComplete(sender, "koth", new String[]{"l"}));
        assertEquals(Arrays.asList("list", "loot"), this.executor.tabComplete(sender, "koth", new String[]{"L"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(sender, "koth", new String[]{"s"}));
        assertNull(this.executor.tabComplete(sender, "koth", new String[]{"l", "extra"}));

        this.player.permission("lazarus.koth.start").permission("lazarus.koth.stopall")
            .permission("lazarus.koth.startingtime").permission("lazarus.koth.stop");
        assertEquals(Arrays.asList("start", "startingtime", "stopall", "stop"),
            this.executor.tabComplete(sender, "koth", new String[]{"s"}));

        TestConsoleSender console = new TestConsoleSender();
        assertEquals(Collections.emptyList(), this.executor.tabComplete(console, "koth", new String[]{"a"}));
        TestConsoleSender admin = new TestConsoleSender("lazarus.koth.admin", "lazarus.koth.area",
            "lazarus.koth.teleport");
        assertEquals(Collections.singletonList("area"), this.executor.tabComplete(admin, "koth", new String[]{"a"}));
        assertEquals(Collections.singletonList("teleport"), this.executor.tabComplete(admin, "koth", new String[]{"t"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(admin, "koth", new String[]{"new"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(admin, "koth", new String[]{"tp"}));
    }

    @Test
    void areaCommandHandlesUsageMissingSelectionPositionsOverlapFailureAndSuccess() {
        this.player.permission("lazarus.koth.area");
        Player sender = this.player.asPlayer();

        this.execute(sender, "area");
        assertEquals(Collections.singletonList("PAREA_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "area", "Ghost");
        assertEquals(Collections.singletonList("PEXISTS Ghost"), this.player.messages());

        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);
        this.player.clearMessages();
        this.execute(sender, "area", "Alpha");
        assertEquals(Collections.singletonList("PAREA_MAKE_SELECTION"), this.player.messages());
        assertEquals(Collections.singletonList(KothSelectionArea.AREA), this.selection.toggledAreas);

        this.selection.existingArea = KothSelectionArea.AREA;
        this.selection.bothPositions = false;
        this.player.clearMessages();
        this.execute(sender, "area", "Alpha");
        assertEquals(Collections.singletonList("PAREA_SET_BOTH"), this.player.messages());

        this.selection.bothPositions = true;
        this.selection.overlap = true;
        this.player.clearMessages();
        this.execute(sender, "area", "Alpha");
        assertEquals(Collections.singletonList("PAREA_OVERLAPPING"), this.player.messages());

        this.selection.overlap = false;
        this.selection.addClaimResult = false;
        this.player.clearMessages();
        this.execute(sender, "area", "Alpha");
        assertTrue(this.player.messages().isEmpty());
        assertTrue(this.selection.removedPlayers.isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());

        this.selection.addClaimResult = true;
        this.selection.claimPlayers.clear();
        this.selection.claimKoths.clear();
        this.execute(sender, "area", "Alpha");
        assertEquals(Collections.singletonList(sender), this.selection.claimPlayers);
        assertEquals(Collections.singletonList(koth), this.selection.claimKoths);
        assertEquals(Collections.singletonList(sender), this.selection.removedPlayers);
        assertEquals(Collections.singletonList("PAREA_CREATED Player Alpha"), this.broadcasts.staffMessages);
    }

    @Test
    void createCommandHandlesExistingSelectionPositionsInvalidDurationDefaultsAndSuccess() {
        this.player.permission("lazarus.koth.create");
        Player sender = this.player.asPlayer();
        this.execute(sender, "create");
        assertEquals(Collections.singletonList("PCREATE_USAGE"), this.player.messages());

        KothData existing = this.koth("Existing");
        when(this.api.getKoth("alpha")).thenReturn(existing);
        this.player.clearMessages();
        this.execute(sender, "create", "alpha");
        assertEquals(Collections.singletonList("PCREATE_ALREADY Existing"), this.player.messages());
        verify(this.api, never()).createKoth(any(), anyString(), anyInt(), any());

        when(this.api.getKoth("Alpha")).thenReturn(null);
        this.player.clearMessages();
        this.execute(sender, "create", "Alpha");
        assertEquals(Collections.singletonList("PCREATE_MAKE_SELECTION"), this.player.messages());
        assertEquals(Collections.singletonList(KothSelectionArea.CAPZONE), this.selection.toggledAreas);

        this.selection.existingArea = KothSelectionArea.CAPZONE;
        this.selection.bothPositions = false;
        this.player.clearMessages();
        this.execute(sender, "new", "Alpha");
        assertEquals(Collections.singletonList("PCREATE_SET_BOTH"), this.player.messages());

        this.selection.bothPositions = true;
        Cuboid cuboid = mock(Cuboid.class);
        this.selection.cuboid = cuboid;
        this.player.clearMessages();
        this.execute(sender, "create", "Alpha", "bad");
        assertEquals(Collections.singletonList("KPINVALID_DURATION"), this.player.messages());
        assertTrue(this.selection.cuboidPlayers.isEmpty());

        this.player.clearMessages();
        this.execute(sender, "create", "Alpha");
        verify(this.api).createKoth(sender, "Alpha", 900, cuboid);
        assertEquals(Collections.singletonList(sender), this.selection.removedPlayers);
        assertEquals(Collections.singletonList("PCREATE_CREATED Alpha"), this.player.messages());

        this.player.clearMessages();
        this.selection.removedPlayers.clear();
        this.execute(sender, "create", "Beta", "60", "extra");
        verify(this.api).createKoth(sender, "Beta", 60, cuboid);
        assertEquals(Collections.singletonList("PCREATE_CREATED Beta"), this.player.messages());
    }

    @Test
    void deleteAndEndCommandsValidateAndBroadcastOrDelegate() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.koth.delete").permission("lazarus.koth.end");

        this.execute(sender, "delete");
        this.execute(sender, "delete", "Ghost");
        assertEquals(Arrays.asList("PREMOVE_USAGE", "PEXISTS Ghost"), this.player.messages());

        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);
        this.execute(sender, "remove", "Alpha", "extra");
        verify(this.api).deleteKoth(sender, koth);
        assertEquals("PREMOVED Alpha", this.player.messages().get(2));

        this.player.clearMessages();
        this.execute(sender, "end");
        this.execute(sender, "end", "Ghost");
        assertEquals(Arrays.asList("PEND_USAGE", "PEXISTS Ghost"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "end", "Alpha");
        assertEquals(Collections.singletonList("PNOT_RUNNING Alpha"), this.player.messages());
        verify(this.api, never()).stopKoth(any());

        RunningKoth running = this.running(koth);
        when(this.api.getRunningKoth("Alpha")).thenReturn(running);
        this.player.clearMessages();
        this.execute(sender, "end", "Alpha");
        verify(running.getCapzone()).setTime(0);
        assertEquals(Collections.singletonList("PENDED Alpha"), this.broadcasts.messages);
    }

    @Test
    void factionPointsAndSetTimeAndStartingTimeValidateAndFormat() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.koth.factionpoints").permission("lazarus.koth.settime")
            .permission("lazarus.koth.startingtime");
        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);
        RunningKoth running = this.running(koth);
        when(this.api.getRunningKoth("Alpha")).thenReturn(running);

        this.execute(sender, "factionpoints");
        this.execute(sender, "factionpoints", "Ghost", "5");
        this.player.clearMessages();
        this.messages.kothPrefix = "LIVE";
        this.execute(sender, "setpoints", "Alpha", "abc");
        assertEquals(Collections.singletonList("PINVALID_NUMBER"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "factionpoints", "Alpha", "-7");
        verify(koth).setFactionPoints(7);
        assertEquals(Collections.singletonList("LIVEPOINTS Alpha 7"), this.broadcasts.messages);

        this.broadcasts.messages.clear();
        this.execute(sender, "settime");
        this.execute(sender, "settime", "Ghost", "10");
        this.execute(sender, "settime", "Alpha", "bad");
        assertEquals(Arrays.asList("LIVESET_TIME_USAGE", "LIVEEXISTS Ghost", "GPINVALID_DURATION"),
            this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "settime", "Alpha", "90");
        verify(running).changeCapTime(90);
        assertEquals(Collections.singletonList("LIVESET_TIME Alpha D90"), this.broadcasts.messages);

        when(this.api.getRunningKoth("Alpha")).thenReturn(null);
        this.player.clearMessages();
        this.execute(sender, "settime", "Alpha", "90");
        assertEquals(Collections.singletonList("LIVENOT_RUNNING Alpha"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "startingtime");
        this.execute(sender, "startingtime", "Ghost", "10");
        this.execute(sender, "startingtime", "Alpha", "bad");
        assertEquals(Arrays.asList("LIVESTARTING_TIME_USAGE", "LIVEEXISTS Ghost", "GPINVALID_DURATION"),
            this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "startingtime", "Alpha", "75");
        verify(koth).setCaptime(75);
        assertEquals(Collections.singletonList("LIVESTARTING_TIME Alpha D75"), this.player.messages());
    }

    @Test
    void startCommandHandlesMaxMissingRunningInvalidAndDurationSelection() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.koth.start");
        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);

        this.execute(sender, "start");
        assertEquals(Collections.singletonList("PSTART_USAGE"), this.player.messages());

        this.player.clearMessages();
        when(this.api.isMaxRunningKothsReached()).thenReturn(true);
        this.execute(sender, "start", "Ghost");
        assertEquals(Collections.singletonList("PMAX"), this.player.messages());
        verify(this.api, never()).getKoth("Ghost");

        when(this.api.isMaxRunningKothsReached()).thenReturn(false);
        this.player.clearMessages();
        this.execute(sender, "start", "Ghost");
        assertEquals(Collections.singletonList("PEXISTS Ghost"), this.player.messages());

        RunningKoth running = this.running(koth);
        when(this.api.getRunningKoth("Alpha")).thenReturn(running);
        this.player.clearMessages();
        this.execute(sender, "start", "Alpha");
        assertEquals(Collections.singletonList("PALREADY_RUNNING Alpha"), this.player.messages());
        verify(this.api, never()).startKoth(any(), anyInt());

        when(this.api.getRunningKoth("Alpha")).thenReturn(null);
        this.player.clearMessages();
        this.execute(sender, "start", "Alpha", "bad");
        assertEquals(Collections.singletonList("GPINVALID_DURATION"), this.player.messages());
        verify(this.api, never()).startKoth(any(), anyInt());

        this.execute(sender, "start", "Alpha");
        verify(this.api).startKoth(koth, 300);

        this.execute(sender, "start", "Alpha", "45", "ignored");
        verify(this.api).startKoth(koth, 45);
    }

    @Test
    void stopAllAndStopCommandsValidateAndBroadcast() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.koth.stopall").permission("lazarus.koth.stop");
        when(this.api.getRunningKoths()).thenReturn(Collections.emptyList());

        this.execute(sender, "stopall");
        assertEquals(Collections.singletonList("PNO_RUNNING"), this.player.messages());

        this.player.clearMessages();
        when(this.api.getRunningKoths()).thenReturn(Collections.singletonList(mock(RunningKoth.class)));
        this.execute(sender, "stopall");
        verify(this.api).stopAllKoths();
        assertEquals(Collections.singletonList("PSTOPPED_ALL Player"), this.broadcasts.messages);

        this.execute(sender, "stop");
        this.execute(sender, "stop", "Ghost");
        assertEquals(Arrays.asList("PSTOP_USAGE", "PEXISTS Ghost"), this.player.messages());

        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);
        this.player.clearMessages();
        this.execute(sender, "stop", "Alpha");
        assertEquals(Collections.singletonList("PNOT_RUNNING Alpha"), this.player.messages());
        verify(this.api, never()).stopKoth(any());

        RunningKoth running = this.running(koth);
        when(this.api.getRunningKoth("Alpha")).thenReturn(running);
        this.player.clearMessages();
        this.execute(sender, "stop", "Alpha");
        verify(this.api).stopKoth(running);
        assertTrue(this.player.messages().isEmpty());
        assertEquals(Arrays.asList("PSTOPPED_ALL Player", "PSTOPPED Player Alpha"), this.broadcasts.messages);
    }

    @Test
    void lootAndTeleportCommandsValidateAndActOnPlayer() {
        this.player.permission("lazarus.koth.loot").permission("lazarus.koth.teleport");
        Player sender = this.player.asPlayer();
        KothData koth = this.koth("Alpha");
        when(this.api.getKoth("Alpha")).thenReturn(koth);

        this.execute(sender, "loot");
        this.execute(sender, "loot", "Ghost");
        assertEquals(Arrays.asList("PLOOT_USAGE", "PEXISTS Ghost"), this.player.messages());

        LootData loot = mock(LootData.class);
        Inventory inventory = mock(Inventory.class);
        when(loot.getInventory()).thenReturn(inventory);
        when(koth.getLoot()).thenReturn(loot);
        this.execute(sender, "loot", "Alpha");
        assertEquals(Collections.singletonList(inventory), this.player.openedInventories());

        this.execute(sender, "teleport");
        this.execute(sender, "teleport", "Ghost");
        assertEquals(Arrays.asList("PLOOT_USAGE", "PEXISTS Ghost", "PTELEPORT_USAGE", "PEXISTS Ghost"),
            this.player.messages());

        Cuboid cuboid = mock(Cuboid.class);
        Location center = mock(Location.class);
        when(koth.getCuboid()).thenReturn(cuboid);
        when(cuboid.getCenter()).thenReturn(center);
        this.execute(sender, "tp", "Alpha", "extra");
        assertEquals(Collections.singletonList(center), this.player.teleported());
    }
}
