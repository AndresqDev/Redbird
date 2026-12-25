package me.qiooip.lazarus.modules.conquest.bukkit.command;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.conquest.ConquestData;
import me.qiooip.lazarus.games.conquest.RunningConquest;
import me.qiooip.lazarus.games.conquest.ZoneType;
import me.qiooip.lazarus.games.loot.LootData;
import me.qiooip.lazarus.modules.conquest.api.ConquestApi;
import me.qiooip.lazarus.modules.conquest.api.ConquestFactionRef;
import me.qiooip.lazarus.modules.conquest.api.ConquestMessage;
import me.qiooip.lazarus.modules.conquest.api.ConquestSelectionArea;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestBroadcasts;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFactions;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestFormatter;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestMessages;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSelection;
import me.qiooip.lazarus.modules.conquest.support.FakeConquestSettings;
import me.qiooip.lazarus.modules.conquest.support.TestConquestPlayer;
import me.qiooip.lazarus.modules.conquest.support.TestConsoleSender;
import me.qiooip.lazarus.modules.loot.api.LootApi;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConquestCommandTest {

    private ConquestApi api;
    private FakeConquestMessages messages;
    private FakeConquestBroadcasts broadcasts;
    private FakeConquestSettings settings;
    private FakeConquestFormatter formatter;
    private FakeConquestFactions factions;
    private FakeConquestSelection selection;
    private LootApi lootApi;
    private ConquestCommandExecutor executor;
    private TestConquestPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(ConquestApi.class);
        this.messages = new FakeConquestMessages();
        this.broadcasts = new FakeConquestBroadcasts();
        this.settings = new FakeConquestSettings();
        this.formatter = new FakeConquestFormatter();
        this.factions = new FakeConquestFactions();
        this.selection = new FakeConquestSelection();
        this.lootApi = mock(LootApi.class);
        this.executor = new ConquestCommandExecutor(this.api, this.messages, this.broadcasts, this.settings,
            this.formatter, this.factions, this.selection, () -> this.lootApi);
        this.player = new TestConquestPlayer("Player");
    }

    private boolean execute(CommandSender sender, String... args) {
        return this.executor.execute(sender, "conquest", args);
    }

    private ConquestData dataWithAllZones() {
        ConquestData data = mock(ConquestData.class);
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        for(ZoneType type : ZoneType.values()) {
            cuboids.put(type, mock(Cuboid.class));
        }
        when(data.getCuboids()).thenReturn(cuboids);
        return data;
    }

    @Test
    void usageUnknownPermissionsAndConsoleRules() {
        this.execute(this.player.asPlayer());
        assertEquals(Collections.singletonList("PLAYER_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.messages.playerUsage = Collections.singletonList("LIVE_PLAYER");
        this.execute(this.player.asPlayer());
        assertEquals(Collections.singletonList("LIVE_PLAYER"), this.player.messages());

        this.player.clearMessages();
        this.player.permission("lazarus.conquest.admin");
        this.messages.adminUsage = new java.util.ArrayList<>(Arrays.asList("A1", "A2"));
        this.execute(this.player.asPlayer());
        assertEquals(Arrays.asList("A1", "A2"), this.player.messages());

        this.player.clearMessages();
        this.messages.prefix = "LIVE";
        this.execute(this.player.asPlayer(), "bogus");
        assertEquals(Collections.singletonList("PNOT_FOUND bogus"), this.player.messages());

        this.player.clearMessages();
        String[] denied = {"area", "setcapzone", "setpoints", "start", "stop", "teleport", "tp"};
        for(String sub : denied) {
            this.player.clearMessages();
            this.execute(this.player.asPlayer(), sub);
            assertEquals(Collections.singletonList("PNO_PERMISSION"), this.player.messages(),
                "subcommand " + sub);
        }

        TestConsoleSender console = new TestConsoleSender();
        for(String sub : new String[]{"area", "loot", "setcapzone", "teleport", "tp"}) {
            console.clearMessages();
            this.execute(console, sub);
            assertEquals(Collections.singletonList("PFOR_PLAYERS_ONLY"), console.getMessages(),
                "subcommand " + sub);
        }

        console.clearMessages();
        this.execute(console, "start");
        assertEquals(Collections.singletonList("PNO_PERMISSION"), console.getMessages());
    }

    @Test
    void infoCommandAndConsoleInfo() {
        ConquestData data = mock(ConquestData.class);
        Map<ZoneType, Cuboid> cuboids = new EnumMap<>(ZoneType.class);
        cuboids.put(ZoneType.RED, null);
        for(ZoneType type : ZoneType.values()) {
            if(type != ZoneType.RED) cuboids.put(type, mock(Cuboid.class));
        }
        when(data.getCuboids()).thenReturn(cuboids);
        when(this.api.getConquest()).thenReturn(data);

        this.execute(this.player.asPlayer(), "info");
        assertEquals(Collections.singletonList("PNOT_SETUP"), this.player.messages());

        ConquestData full = this.dataWithAllZones();
        when(this.api.getConquest()).thenReturn(full);
        this.player.clearMessages();
        this.execute(this.player.asPlayer(), "info");

        assertEquals(Arrays.asList("F:INFO <red_location>", "F:CAP <captime>", "F:WIN <points>"),
            this.player.messages());
        assertEquals(Collections.singletonList(full), this.formatter.formattedData);

        TestConsoleSender console = new TestConsoleSender();
        this.execute(console, "info");
        assertEquals(Arrays.asList("F:INFO <red_location>", "F:CAP <captime>", "F:WIN <points>"),
            console.getMessages());
    }

    @Test
    void areaCommandHandlesSelectionFlowAndStaffBroadcast() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.conquest.area");

        this.execute(sender, "area");
        assertEquals(Collections.singletonList("PAREA_MAKE_SELECTION"), this.player.messages());
        assertEquals(Collections.singletonList(ConquestSelectionArea.AREA), this.selection.toggledAreas);

        this.selection.existingArea = ConquestSelectionArea.AREA;
        this.player.clearMessages();
        this.execute(sender, "area", "extra");
        assertEquals(Collections.singletonList("PAREA_SET_BOTH"), this.player.messages());

        this.selection.bothPositions = true;
        this.selection.overlap = true;
        this.player.clearMessages();
        this.execute(sender, "area");
        assertEquals(Collections.singletonList("PAREA_OVERLAPPING"), this.player.messages());

        this.selection.overlap = false;
        this.selection.addClaimResult = false;
        this.player.clearMessages();
        this.execute(sender, "area");
        assertTrue(this.player.messages().isEmpty());
        assertTrue(this.selection.removedPlayers.isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());

        this.selection.addClaimResult = true;
        this.selection.claimPlayers.clear();
        this.execute(sender, "area");
        assertEquals(Collections.singletonList(sender), this.selection.claimPlayers);
        assertEquals(Collections.singletonList(sender), this.selection.removedPlayers);
        assertEquals(Collections.singletonList("PAREA_CREATED Player"), this.broadcasts.staffMessages);
    }

    @Test
    void setCapzoneValidatesZoneSelectionAndMutatesConquestData() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.conquest.setcapzone");
        this.execute(sender, "setcapzone");
        assertEquals(Collections.singletonList("PSET_CAPZONE_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "setcapzone", "purple");
        assertEquals(Collections.singletonList("PINVALID_ZONE"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "setcapzone", "red");
        assertEquals(Collections.singletonList("PSET_CAPZONE_MAKE_SELECTION"), this.player.messages());
        assertEquals(Collections.singletonList(ConquestSelectionArea.CAPZONE), this.selection.toggledAreas);

        this.selection.existingArea = ConquestSelectionArea.CAPZONE;
        this.player.clearMessages();
        this.execute(sender, "setcapzone", "blue");
        assertEquals(Collections.singletonList("PSET_CAPZONE_SET_BOTH"), this.player.messages());

        this.selection.bothPositions = true;
        Cuboid cuboid = mock(Cuboid.class);
        this.selection.cuboid = cuboid;
        ConquestData data = mock(ConquestData.class);
        when(this.api.getConquest()).thenReturn(data);
        this.player.clearMessages();
        this.execute(sender, "setcapzone", "RED", "ignored");

        verify(data).setCuboid(ZoneType.RED, cuboid);
        assertEquals(Collections.singletonList(sender), this.selection.removedPlayers);
        assertEquals(Collections.singletonList("PSET_CAPZONE_CREATED \u00a7cRed"), this.player.messages());
    }

    @Test
    void lootCommandOpensConquestLootAndValidatesPlayerOnly() {
        Player sender = this.player.asPlayer();
        LootData loot = mock(LootData.class);
        Inventory inventory = mock(Inventory.class);
        when(loot.getInventory()).thenReturn(inventory);
        when(this.lootApi.getLootByName("Conquest")).thenReturn(loot);

        this.execute(sender, "loot", "ignored");

        assertEquals(Collections.singletonList(inventory), this.player.openedInventories());
        this.execute(sender, "loot");
        assertEquals(2, this.player.openedInventories().size());
    }

    @Test
    void setPointsValidatesRunningFactionNumberAndClampsToWinLimit() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.conquest.setpoints");
        RunningConquest running = mock(RunningConquest.class);

        this.execute(sender, "setpoints");
        this.execute(sender, "setpoints", "Faction");
        assertEquals(Arrays.asList("PSET_POINTS_USAGE", "PSET_POINTS_USAGE"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "setpoints", "Faction", "5");
        assertEquals(Collections.singletonList("PNOT_RUNNING"), this.player.messages());

        when(this.api.getRunningConquest()).thenReturn(running);
        this.factions.searchResult = null;
        this.player.clearMessages();
        this.execute(sender, "setpoints", "Ghost", "5");
        assertEquals(Collections.singletonList("PINVALID_FACTION Ghost"), this.player.messages());
        assertEquals(Collections.singletonList("Ghost"), this.factions.searchArguments);

        ConquestFactionRef ref = new ConquestFactionRef(UUID.randomUUID(), "Faction");
        this.factions.searchResult = ref;
        this.messages.prefix = "LIVE";
        this.messages.put(ConquestMessage.COMMANDS_INVALID_NUMBER, "BAD_NUMBER");
        this.player.clearMessages();
        this.execute(sender, "setpoints", "Faction", "abc");
        assertEquals(Collections.singletonList("PBAD_NUMBER"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "setpoints", "Faction", "500", "ignored");
        assertEquals(Collections.singletonList(running), this.factions.pointRunnings);
        assertEquals(Collections.singletonList(ref.getId()), this.factions.pointFactions);
        assertEquals(Collections.singletonList(299), this.factions.pointAmounts);
        assertEquals(Collections.singletonList("LIVEPOINTS Faction 299"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "setpoints", "Faction", "-7");
        assertEquals(Collections.singletonList(-7), this.factions.pointAmounts.get(1));
        assertEquals(Collections.singletonList("LIVEPOINTS Faction -7"), this.player.messages());

        this.settings.pointsToWin = 0;
        this.player.clearMessages();
        this.execute(sender, "setpoints", "Faction", "5");
        assertEquals(Collections.singletonList(-1), this.factions.pointAmounts.get(2));
    }

    @Test
    void startAndStopCommandsHandleActiveStatesAndBroadcast() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.conquest.start").permission("lazarus.conquest.stop");

        when(this.api.isActive()).thenReturn(false);
        this.execute(sender, "start");
        verify(this.api).startConquest(sender);
        assertTrue(this.player.messages().isEmpty());

        when(this.api.isActive()).thenReturn(true);
        this.player.clearMessages();
        this.execute(sender, "start");
        assertEquals(Collections.singletonList("PALREADY_RUNNING"), this.player.messages());
        verify(this.api, org.mockito.Mockito.times(1)).startConquest(sender);

        this.execute(sender, "stop");
        verify(this.api).stopConquest(false);
        assertEquals(Collections.singletonList("PSTOPPED Player"), this.broadcasts.messages);

        when(this.api.isActive()).thenReturn(false);
        this.player.clearMessages();
        this.execute(sender, "stop");
        assertEquals(Collections.singletonList("PNOT_RUNNING"), this.player.messages());
        verify(this.api, org.mockito.Mockito.times(1)).stopConquest(false);
    }

    @Test
    void teleportCommandValidatesZoneAndZoneSetup() {
        Player sender = this.player.asPlayer();
        this.player.permission("lazarus.conquest.teleport");
        ConquestData data = mock(ConquestData.class);
        when(this.api.getConquest()).thenReturn(data);

        this.execute(sender, "teleport");
        this.execute(sender, "tp", "purple");
        assertEquals(Arrays.asList("PTELEPORT_USAGE", "PINVALID_ZONE"), this.player.messages());

        this.player.clearMessages();
        this.execute(sender, "tp", "green");
        assertEquals(Collections.singletonList("PZONE_NOT_SET \u00a7aGreen"), this.player.messages());

        Cuboid cuboid = mock(Cuboid.class);
        Location center = mock(Location.class);
        when(cuboid.getCenter()).thenReturn(center);
        when(data.getCuboid(ZoneType.YELLOW)).thenReturn(cuboid);
        this.execute(sender, "teleport", "yellow", "ignored");
        assertEquals(Collections.singletonList(center), this.player.teleported());
    }

    @Test
    void tabCompletionOrderPrefixPermissionsAndMultiArgumentFallback() {
        Player sender = this.player.asPlayer();

        assertEquals(Arrays.asList("info", "loot"), this.executor.tabComplete(sender, "conquest", new String[]{""}));
        assertEquals(Collections.singletonList("loot"), this.executor.tabComplete(sender, "conquest", new String[]{"l"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(sender, "conquest", new String[]{"s"}));
        assertNull(this.executor.tabComplete(sender, "conquest", new String[]{"a", "extra"}));

        this.player.permission("lazarus.conquest.area").permission("lazarus.conquest.start")
            .permission("lazarus.conquest.stop").permission("lazarus.conquest.setcapzone")
            .permission("lazarus.conquest.setpoints").permission("lazarus.conquest.teleport");
        assertEquals(Arrays.asList("setcapzone", "setpoints", "start", "stop"),
            this.executor.tabComplete(sender, "conquest", new String[]{"s"}));
        assertEquals(Arrays.asList("area", "info", "loot", "setcapzone", "setpoints", "start", "stop", "teleport"),
            this.executor.tabComplete(sender, "conquest", new String[]{""}));

        TestConsoleSender admin = new TestConsoleSender("lazarus.conquest.admin", "lazarus.conquest.teleport");
        assertEquals(Collections.singletonList("teleport"),
            this.executor.tabComplete(admin, "conquest", new String[]{"t"}));
        assertEquals(Collections.emptyList(), this.executor.tabComplete(admin, "conquest", new String[]{"tp"}));
    }
}
