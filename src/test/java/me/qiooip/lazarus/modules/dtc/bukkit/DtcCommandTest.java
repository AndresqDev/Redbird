package me.qiooip.lazarus.modules.dtc.bukkit;

import me.qiooip.lazarus.games.dtc.DtcData;
import me.qiooip.lazarus.modules.dtc.api.DtcApi;
import me.qiooip.lazarus.modules.dtc.api.DtcSelection;
import me.qiooip.lazarus.modules.dtc.bukkit.command.DtcCommandExecutor;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcBroadcasts;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcLocationFormatter;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcLoot;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcMessages;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcSelection;
import me.qiooip.lazarus.modules.dtc.support.FakeDtcSettings;
import me.qiooip.lazarus.modules.dtc.support.TestConsoleSender;
import me.qiooip.lazarus.modules.dtc.support.TestDtcLocation;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DtcCommandTest {

    private DtcApi api;
    private DtcData data;
    private FakeDtcSettings settings;
    private FakeDtcMessages messages;
    private FakeDtcBroadcasts broadcasts;
    private FakeDtcLocationFormatter formatter;
    private FakeDtcSelection selection;
    private FakeDtcLoot loot;
    private DtcCommandExecutor executor;
    private Player player;
    private List<String> playerMessages;
    private Set<String> playerPermissions;
    private final java.util.Map<Player, List<String>> capturedMessages = new java.util.IdentityHashMap<>();

    @BeforeEach
    void setUp() {
        this.api = mock(DtcApi.class);
        this.data = new DtcData();
        when(this.api.getDtcData()).thenReturn(this.data);
        when(this.api.isActive()).thenReturn(false);
        this.settings = new FakeDtcSettings();
        this.messages = new FakeDtcMessages();
        this.broadcasts = new FakeDtcBroadcasts();
        this.formatter = new FakeDtcLocationFormatter();
        this.selection = new FakeDtcSelection();
        this.loot = new FakeDtcLoot();
        this.executor = new DtcCommandExecutor(this.api, this.messages, this.settings, this.broadcasts,
            this.formatter, this.selection, this.loot);
        this.player = this.createPlayer("Player");
    }

    private Player createPlayer(String name) {
        Player mockPlayer = mock(Player.class);
        List<String> captured = new ArrayList<>();
        Set<String> permissions = new HashSet<>();
        when(mockPlayer.getName()).thenReturn(name);
        when(mockPlayer.hasPermission(anyString()))
            .thenAnswer(invocation -> permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            captured.add(invocation.getArgument(0));
            return null;
        }).when(mockPlayer).sendMessage(anyString());
        if(name.equals("Player")) {
            this.playerMessages = captured;
            this.playerPermissions = permissions;
        }
        this.capturedMessages.put(mockPlayer, captured);
        return mockPlayer;
    }

    private List<String> messagesOf(Player target) {
        return this.capturedMessages.get(target);
    }

    private void execute(CommandSender sender, String... args) {
        this.executor.execute(sender, "dtc", args);
    }

    private void allow(String... permissions) {
        Collections.addAll(this.playerPermissions, permissions);
    }

    @Test
    void usageDependsOnAdminPermissionAndUnknownSubcommandUsesCapturedPrefix() {
        this.execute(this.player);

        assertEquals(Arrays.asList("PU1", "PU2"), this.playerMessages);

        this.playerMessages.clear();
        this.allow("lazarus.dtc.admin");
        this.execute(this.player);

        assertEquals(Arrays.asList("AU1", "AU2"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "bogus", "extra");

        assertEquals(Collections.singletonList("PCOMMANDS_COMMAND_NOT_FOUND bogus"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "info");

        assertEquals(Collections.singletonList("LIVEINFO_NOT_SETUP"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "bogus");

        assertEquals(Collections.singletonList("PCOMMANDS_COMMAND_NOT_FOUND bogus"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "start");

        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.playerMessages);
    }

    @Test
    void playerCommandsRequireTheirPermissionsExceptInfoAndLoot() {
        this.execute(this.player, "start");
        this.execute(this.player, "stop");
        this.execute(this.player, "sethealth", "5");
        this.execute(this.player, "area");
        this.execute(this.player, "set");
        this.execute(this.player, "tp");

        assertEquals(Arrays.asList("PCOMMANDS_NO_PERMISSION", "PCOMMANDS_NO_PERMISSION",
            "PCOMMANDS_NO_PERMISSION", "PCOMMANDS_NO_PERMISSION", "PCOMMANDS_NO_PERMISSION",
            "PCOMMANDS_NO_PERMISSION"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "info");

        assertEquals(Collections.singletonList("PINFO_NOT_SETUP"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "loot");

        assertTrue(this.playerMessages.isEmpty());
        assertEquals(Collections.singletonList(this.player), this.loot.players);

        this.allow("lazarus.dtc.start");
        this.execute(this.player, "start");

        verify(this.api).startDtc(this.player, 300);
    }

    @Test
    void consoleChecksPlayersOnlyBeforePermissionAndRequiresSubcommandPermissions() {
        TestConsoleSender console = new TestConsoleSender("lazarus.dtc.admin");

        this.execute(console, "loot");
        this.execute(console, "area");
        this.execute(console, "set");
        this.execute(console, "tp");
        this.execute(console, "info");
        this.execute(console, "start");

        assertEquals(Arrays.asList("PCOMMANDS_FOR_PLAYERS_ONLY", "PCOMMANDS_FOR_PLAYERS_ONLY",
            "PCOMMANDS_FOR_PLAYERS_ONLY", "PCOMMANDS_FOR_PLAYERS_ONLY", "PINFO_NOT_SETUP",
            "PCOMMANDS_NO_PERMISSION"), console.getMessages());

        TestConsoleSender allowed = new TestConsoleSender("lazarus.dtc.start", "lazarus.dtc.sethealth");
        this.execute(allowed, "start");
        verify(this.api).startDtc(allowed, 300);

        when(this.api.isActive()).thenReturn(true);
        this.execute(allowed, "sethealth", "8");

        assertEquals(Collections.singletonList("PCHANGED 8"), this.broadcasts.messages);
    }

    @Test
    void infoCommandUsesCoreBreaksConfigurationAndFormattedLocation() {
        Block block = mock(Block.class);
        this.data.setLocation(TestDtcLocation.create(1100, 4, 1100, block));
        this.data.setBreaksLeft(9);
        this.settings.coreBreaks = 321;

        this.execute(this.player, "info", "ignored");

        assertEquals(Collections.singletonList("INFO world:1100,4,1100 321"), this.playerMessages);
    }

    @Test
    void startCommandChecksActiveThenUsesConfigOrParsedArgument() {
        when(this.api.isActive()).thenReturn(true);
        this.allow("lazarus.dtc.start");
        this.execute(this.player, "start");

        assertEquals(Collections.singletonList("PEXCEPTION_ALREADY_RUNNING"), this.playerMessages);
        verify(this.api, never()).startDtc(any(), org.mockito.ArgumentMatchers.anyInt());

        when(this.api.isActive()).thenReturn(false);
        this.playerMessages.clear();
        this.execute(this.player, "start");
        this.execute(this.player, "start", "7");
        this.execute(this.player, "start", "-4");
        this.execute(this.player, "start", "5", "ignored");
        this.execute(this.player, "start", "abc");

        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), this.playerMessages);
        verify(this.api).startDtc(this.player, 300);
        verify(this.api).startDtc(this.player, 7);
        verify(this.api).startDtc(this.player, -4);
        verify(this.api).startDtc(this.player, 5);
        verify(this.api, never()).startDtc(this.player, 0);
    }

    @Test
    void stopCommandChecksActiveAndBroadcastsStoppedMessage() {
        this.allow("lazarus.dtc.stop");
        this.execute(this.player, "stop", "ignored");

        assertEquals(Collections.singletonList("PEXCEPTION_NOT_RUNNING"), this.playerMessages);
        verify(this.api, never()).stopDtc(any());

        this.playerMessages.clear();
        when(this.api.isActive()).thenReturn(true);
        this.execute(this.player, "stop");

        verify(this.api).stopDtc(null);
        assertEquals(Collections.singletonList("PSTOPPED Player"), this.broadcasts.messages);
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void setHealthChecksUsageThenActiveThenNumberAndClampsAbsoluteValue() {
        this.allow("lazarus.dtc.sethealth");
        this.execute(this.player, "sethealth");

        assertEquals(Collections.singletonList("PSET_HEALTH_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "sethealth", "abc");

        assertEquals(Collections.singletonList("PEXCEPTION_NOT_RUNNING"), this.playerMessages);
        verify(this.api, never()).stopDtc(any());

        when(this.api.isActive()).thenReturn(true);
        this.playerMessages.clear();
        this.execute(this.player, "sethealth", "abc");

        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), this.playerMessages);
        assertTrue(this.broadcasts.messages.isEmpty());

        this.execute(this.player, "sethealth", "5");
        assertEquals(5, this.data.getBreaksLeft());
        assertEquals(Collections.singletonList("PCHANGED 5"), this.broadcasts.messages);

        this.broadcasts.messages.clear();
        this.execute(this.player, "sethealth", "-3");
        assertEquals(3, this.data.getBreaksLeft());
        assertEquals(Collections.singletonList("PCHANGED 3"), this.broadcasts.messages);

        this.broadcasts.messages.clear();
        this.execute(this.player, "sethealth", "0");
        assertEquals(1, this.data.getBreaksLeft());
        assertEquals(Collections.singletonList("PCHANGED 1"), this.broadcasts.messages);
    }

    @Test
    void teleportCommandRequiresCoreAndTeleportsWithOffset() {
        this.allow("lazarus.dtc.teleport");
        this.execute(this.player, "tp", "ignored");

        assertEquals(Collections.singletonList("PTELEPORT_CORE_NOT_SET"), this.playerMessages);
        verify(this.player, never()).teleport(any(Location.class));

        Block block = mock(Block.class);
        Location location = TestDtcLocation.create(1100, 4, 1100, block);
        this.data.setLocation(location);
        this.playerMessages.clear();
        this.execute(this.player, "teleport", "ignored");

        ArgumentCaptor<Location> captor = ArgumentCaptor.forClass(Location.class);
        verify(this.player).teleport(captor.capture());
        Location teleported = captor.getValue();
        assertEquals(this.data.getLocation().getWorld(), teleported.getWorld());
        assertEquals(1100.5D, teleported.getX());
        assertEquals(6.0D, teleported.getY());
        assertEquals(1100.5D, teleported.getZ());
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void setCommandRequiresObsidianAndClearsInactiveCore() {
        this.allow("lazarus.dtc.set");
        when(this.player.getTargetBlock((HashSet<Byte>) null, 5)).thenReturn(null);

        this.execute(this.player, "set");

        assertEquals(Collections.singletonList("PSET_MUST_BE_OBSIDIAN"), this.playerMessages);

        Block stone = mock(Block.class);
        when(stone.getType()).thenReturn(Material.STONE);
        when(this.player.getTargetBlock((HashSet<Byte>) null, 5)).thenReturn(stone);
        this.playerMessages.clear();

        this.execute(this.player, "set");

        assertEquals(Collections.singletonList("PSET_MUST_BE_OBSIDIAN"), this.playerMessages);

        Block obsidian = mock(Block.class);
        Location targetLocation = TestDtcLocation.create(12, 34, 56, obsidian);
        when(obsidian.getType()).thenReturn(Material.OBSIDIAN);
        when(obsidian.getLocation()).thenReturn(targetLocation);
        when(this.player.getTargetBlock((HashSet<Byte>) null, 5)).thenReturn(obsidian);
        this.playerMessages.clear();

        this.execute(this.player, "set");

        assertSame(targetLocation, this.data.getLocation());
        verify(obsidian).setType(Material.AIR);
        assertEquals(Collections.singletonList("PCORE world:12,34,56"), this.playerMessages);

        when(this.api.isActive()).thenReturn(true);
        Block activeBlock = mock(Block.class);
        Location activeLocation = TestDtcLocation.create(1, 2, 3, activeBlock);
        when(activeBlock.getType()).thenReturn(Material.OBSIDIAN);
        when(activeBlock.getLocation()).thenReturn(activeLocation);
        when(this.player.getTargetBlock((HashSet<Byte>) null, 5)).thenReturn(activeBlock);
        this.playerMessages.clear();

        this.execute(this.player, "set");

        assertSame(activeLocation, this.data.getLocation());
        verify(activeBlock, never()).setType(Material.AIR);
        assertEquals(Collections.singletonList("PCORE world:1,2,3"), this.playerMessages);
    }

    @Test
    void lootCommandOpensConfiguredLootWithoutMessages() {
        this.execute(this.player, "loot");

        assertEquals(Collections.singletonList(this.player), this.loot.players);
        assertTrue(this.playerMessages.isEmpty());
    }

    @Test
    void areaCommandMapsEveryOutcomeToLegacyMessagesOrStaffBroadcast() {
        this.allow("lazarus.dtc.area");

        this.selection.outcome = DtcSelection.AreaOutcome.SELECTION_STARTED;
        this.execute(this.player, "area");
        assertEquals(Collections.singletonList("PAREA_MAKE_A_SELECTION"), this.playerMessages);

        this.playerMessages.clear();
        this.selection.outcome = DtcSelection.AreaOutcome.POSITIONS_MISSING;
        this.execute(this.player, "area");
        assertEquals(Collections.singletonList("PAREA_SET_BOTH_POSITIONS"), this.playerMessages);

        this.playerMessages.clear();
        this.selection.outcome = DtcSelection.AreaOutcome.OVERLAPPING;
        this.execute(this.player, "area");
        assertEquals(Collections.singletonList("PAREA_CLAIM_OVERLAPPING"), this.playerMessages);

        this.playerMessages.clear();
        this.selection.outcome = DtcSelection.AreaOutcome.CLAIM_FAILED;
        this.execute(this.player, "area");
        assertTrue(this.playerMessages.isEmpty());
        assertTrue(this.broadcasts.staffMessages.isEmpty());

        this.selection.outcome = DtcSelection.AreaOutcome.CREATED;
        this.execute(this.player, "area");
        assertTrue(this.playerMessages.isEmpty());
        assertEquals(Collections.singletonList("PAREA Player"), this.broadcasts.staffMessages);
        assertEquals(Collections.nCopies(5, this.player), this.selection.players);
    }

    @Test
    void tabCompleteFiltersByNamePrefixAndPermissionAndDisableClearsCommands() {
        assertEquals(null, this.executor.tabComplete(this.player, "dtc", new String[0]));
        assertEquals(null, this.executor.tabComplete(this.player, "dtc", new String[] {"s", "x"}));
        assertEquals(Arrays.asList("info", "loot"),
            this.executor.tabComplete(this.player, "dtc", new String[] {""}));
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player, "dtc", new String[] {"s"}));

        this.allow("lazarus.dtc.area", "lazarus.dtc.loot", "lazarus.dtc.set", "lazarus.dtc.sethealth",
            "lazarus.dtc.start", "lazarus.dtc.stop", "lazarus.dtc.teleport");
        assertEquals(Arrays.asList("area", "info", "loot", "set", "sethealth", "start", "stop", "teleport"),
            this.executor.tabComplete(this.player, "dtc", new String[] {""}));
        assertEquals(Collections.singletonList("teleport"),
            this.executor.tabComplete(this.player, "dtc", new String[] {"T"}));

        Player partial = this.createPlayer("Partial");
        when(partial.hasPermission(anyString()))
            .thenAnswer(invocation -> "lazarus.dtc.stop".equals(invocation.getArgument(0)));
        assertEquals(Collections.singletonList("stop"),
            this.executor.tabComplete(partial, "dtc", new String[] {"s"}));

        this.executor.disable();

        this.execute(this.player, "info");
        assertEquals(Collections.singletonList("PCOMMANDS_COMMAND_NOT_FOUND info"), this.playerMessages);
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player, "dtc", new String[] {""}));
    }

    @Test
    void infoCommandShowsNotSetupWhenLocationMissing() {
        this.execute(this.player, "info");

        assertEquals(Collections.singletonList("PINFO_NOT_SETUP"), this.playerMessages);
    }
}
