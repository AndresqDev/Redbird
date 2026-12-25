package me.qiooip.lazarus.modules.mountain.bukkit;

import me.qiooip.lazarus.games.Cuboid;
import me.qiooip.lazarus.games.mountain.MountainData;
import me.qiooip.lazarus.games.mountain.MountainType;
import me.qiooip.lazarus.modules.mountain.api.MountainApi;
import me.qiooip.lazarus.modules.mountain.api.MountainSelection;
import me.qiooip.lazarus.modules.mountain.bukkit.command.MountainCommandExecutor;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainBroadcasts;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainFormatter;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainMessages;
import me.qiooip.lazarus.modules.mountain.support.FakeMountainSelection;
import me.qiooip.lazarus.modules.mountain.support.TestConsoleSender;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MountainCommandTest {

    private MountainApi api;
    private FakeMountainMessages messages;
    private FakeMountainBroadcasts broadcasts;
    private FakeMountainFormatter formatter;
    private FakeMountainSelection selection;
    private MountainCommandExecutor executor;
    private Player player;
    private List<String> playerMessages;
    private Set<String> playerPermissions;

    @BeforeEach
    void setUp() {
        this.api = mock(MountainApi.class);
        when(this.api.nextRespawnString()).thenReturn("PCAPTURED");
        this.messages = new FakeMountainMessages();
        this.broadcasts = new FakeMountainBroadcasts();
        this.formatter = new FakeMountainFormatter();
        this.selection = new FakeMountainSelection();
        this.executor = new MountainCommandExecutor(this.api, this.messages, this.broadcasts,
            this.formatter, this.selection);
        this.player = mock(Player.class);
        this.playerMessages = new ArrayList<>();
        this.playerPermissions = new HashSet<>();
        when(this.player.getName()).thenReturn("Player");
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.playerPermissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.playerMessages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
    }

    private void execute(CommandSender sender, String... args) {
        this.executor.execute(sender, "mountain", args);
    }

    private void allow(String... permissions) {
        Collections.addAll(this.playerPermissions, permissions);
    }

    @Test
    void usageDependsOnAdminPermissionAndCapturesPlayerUsage() {
        this.execute(this.player);

        assertEquals(Collections.singletonList("PCAPTURED"), this.playerMessages);

        this.playerMessages.clear();
        this.allow("lazarus.mountain.admin");
        this.execute(this.player);

        assertEquals(Arrays.asList("AU1", "AU2"), this.playerMessages);

        this.messages.adminUsage = new ArrayList<>(Collections.singletonList("LIVE_ADMIN"));
        this.playerMessages.clear();
        this.execute(this.player);

        assertEquals(Collections.singletonList("LIVE_ADMIN"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "bogus");

        assertEquals(Collections.singletonList("PNOT_FOUND bogus"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "list");

        verify(this.api).listMountains(this.player);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void permissionsAndPlayersOnlyAreEnforcedBeforeSubcommandLogic() {
        this.execute(this.player, "create");
        this.execute(this.player, "delete");
        this.execute(this.player, "respawn");
        this.execute(this.player, "tp");
        this.execute(this.player, "time");
        this.execute(this.player, "update");

        assertEquals(Collections.nCopies(6, "PCOMMANDS_NO_PERMISSION"), this.playerMessages);

        TestConsoleSender console = new TestConsoleSender("lazarus.mountain.admin", "lazarus.mountain.create",
            "lazarus.mountain.delete", "lazarus.mountain.respawn", "lazarus.mountain.tp",
            "lazarus.mountain.time", "lazarus.mountain.update", "lazarus.mountain.list");

        this.execute(console, "create");
        this.execute(console, "tp");
        this.execute(console, "new");
        this.execute(console, "list");

        assertEquals(Arrays.asList("PCOMMANDS_FOR_PLAYERS_ONLY", "PCOMMANDS_FOR_PLAYERS_ONLY",
            "PCOMMANDS_FOR_PLAYERS_ONLY"), console.getMessages());
        verify(this.api).listMountains(console);
    }

    @Test
    void createCommandValidatesUsageTypeAndMapsSelectionOutcomes() {
        this.allow("lazarus.mountain.create");
        this.execute(this.player, "create");

        assertEquals(Collections.singletonList("PCREATE_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "create", "stone");

        assertEquals(Collections.singletonList("PEXCEPTION_INCORRECT_TYPE"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.selection.result = new MountainSelection.CreateResult(MountainSelection.AreaOutcome.SELECTION_STARTED, 0);
        this.execute(this.player, "create", "glowstone", "ignored");

        assertEquals(Collections.singletonList("LIVECREATE_MAKE_A_SELECTION"), this.playerMessages);
        assertEquals(Collections.singletonList(this.player), this.selection.players);
        assertEquals(Collections.singletonList(MountainType.GLOWSTONE), this.selection.types);
        assertEquals(Collections.singletonList(this.api), this.selection.apis);

        this.playerMessages.clear();
        this.selection.result = new MountainSelection.CreateResult(MountainSelection.AreaOutcome.POSITIONS_MISSING, 0);
        this.execute(this.player, "create", "ORE");

        assertEquals(Collections.singletonList("LIVECREATE_SET_BOTH_POSITIONS"), this.playerMessages);

        this.playerMessages.clear();
        this.selection.result = new MountainSelection.CreateResult(MountainSelection.AreaOutcome.OVERLAPPING, 0);
        this.execute(this.player, "create", "Ore");

        assertEquals(Collections.singletonList("LIVECREATE_CLAIM_OVERLAPPING"), this.playerMessages);

        this.playerMessages.clear();
        this.selection.result = new MountainSelection.CreateResult(MountainSelection.AreaOutcome.CLAIM_FAILED, 0);
        this.execute(this.player, "create", "GLOWSTONE");

        assertEquals(Collections.emptyList(), this.playerMessages);

        this.selection.result = new MountainSelection.CreateResult(MountainSelection.AreaOutcome.CREATED, 7);
        this.execute(this.player, "create", "GLOWSTONE", "ignored");

        assertEquals(Collections.singletonList("LIVECREATED 7"), this.playerMessages);
        assertEquals(5, this.selection.players.size());
    }

    @Test
    void deleteCommandUsesCapturedPrefixForNumbersAndLivePrefixForMessages() {
        this.allow("lazarus.mountain.delete");
        this.execute(this.player, "delete");

        assertEquals(Collections.singletonList("PREMOVE_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "delete", "abc");

        assertEquals(Collections.singletonList("P" + "COMMANDS_INVALID_NUMBER"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "delete", "9");

        assertEquals(Collections.singletonList("LIVEEXISTS 9"), this.playerMessages);

        MountainData mountain = mock(MountainData.class);
        when(mountain.getId()).thenReturn(3);
        when(this.api.getMountain(3)).thenReturn(mountain);
        this.playerMessages.clear();
        this.execute(this.player, "remove", "3", "ignored");

        verify(this.api).deleteMountain(mountain);
        assertEquals(Collections.singletonList("LIVEREMOVED 3"), this.playerMessages);
    }

    @Test
    void respawnCommandRespawnsAndBroadcastsFormattedMessage() {
        this.allow("lazarus.mountain.respawn");
        this.execute(this.player, "respawn");

        assertEquals(Collections.singletonList("PRESPAWN_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "respawn", "abc");

        assertEquals(Collections.singletonList("P" + "COMMANDS_INVALID_NUMBER"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "respawn", "9");

        assertEquals(Collections.singletonList("LIVEEXISTS 9"), this.playerMessages);

        MountainData mountain = mock(MountainData.class);
        when(mountain.getId()).thenReturn(2);
        when(this.api.getMountain(2)).thenReturn(mountain);
        this.playerMessages.clear();
        this.execute(this.player, "respawn", "2");

        verify(mountain).respawn();
        assertEquals(Collections.singletonList("RESPAWNED M2"), this.broadcasts.messages);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void updateCommandCachesMaterialsAndReportsId() {
        this.allow("lazarus.mountain.update");
        this.execute(this.player, "update");

        assertEquals(Collections.singletonList("PUPDATE_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "update", "abc");

        assertEquals(Collections.singletonList("P" + "COMMANDS_INVALID_NUMBER"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "update", "9");

        assertEquals(Collections.singletonList("LIVEEXISTS 9"), this.playerMessages);

        MountainData mountain = mock(MountainData.class);
        when(mountain.getId()).thenReturn(4);
        when(this.api.getMountain(4)).thenReturn(mountain);
        this.playerMessages.clear();
        this.execute(this.player, "update", "4", "ignored");

        verify(mountain).cacheMaterials();
        assertEquals(Collections.singletonList("LIVEUPDATED 4"), this.playerMessages);
    }

    @Test
    void teleportCommandTeleportsToCuboidCenterAndIgnoresExtraArgs() {
        this.allow("lazarus.mountain.tp");
        this.execute(this.player, "teleport");

        assertEquals(Collections.singletonList("PTELEPORT_USAGE"), this.playerMessages);

        this.playerMessages.clear();
        this.execute(this.player, "teleport", "abc");

        assertEquals(Collections.singletonList("P" + "COMMANDS_INVALID_NUMBER"), this.playerMessages);

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.execute(this.player, "tp", "9");

        assertEquals(Collections.singletonList("LIVEEXISTS 9"), this.playerMessages);

        MountainData mountain = mock(MountainData.class);
        Cuboid cuboid = mock(Cuboid.class);
        Location center = mock(Location.class);
        when(cuboid.getCenter()).thenReturn(center);
        when(mountain.getCuboid()).thenReturn(cuboid);
        when(this.api.getMountain(5)).thenReturn(mountain);
        this.playerMessages.clear();
        this.execute(this.player, "tp", "5", "ignored");

        verify(this.player).teleport(center);
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void timeAndListCommandsDelegateToApiIgnoringArguments() {
        this.allow("lazarus.mountain.time");
        this.execute(this.player, "time", "ignored");

        assertEquals(Collections.singletonList("PCAPTURED"), this.playerMessages);

        when(this.api.nextRespawnString()).thenReturn("NEXT");
        this.playerMessages.clear();
        this.execute(this.player, "time");

        assertEquals(Collections.singletonList("NEXT"), this.playerMessages);

        this.execute(this.player, "list", "ignored");

        verify(this.api).listMountains(this.player);
    }

    @Test
    void tabCompleteFiltersNamesPrefixesAndPermissionsAndDisableClears() {
        assertEquals(null, this.executor.tabComplete(this.player, "mountain", new String[0]));
        assertEquals(null, this.executor.tabComplete(this.player, "mountain", new String[] {"c", "x"}));
        assertEquals(Collections.singletonList("list"),
            this.executor.tabComplete(this.player, "mountain", new String[] {""}));

        this.allow("lazarus.mountain.create", "lazarus.mountain.delete", "lazarus.mountain.respawn",
            "lazarus.mountain.tp", "lazarus.mountain.time", "lazarus.mountain.update");
        assertEquals(Arrays.asList("create", "delete", "list", "respawn", "teleport", "time", "update"),
            this.executor.tabComplete(this.player, "mountain", new String[] {""}));
        assertEquals(Arrays.asList("teleport", "time"),
            this.executor.tabComplete(this.player, "mountain", new String[] {"T"}));
        assertEquals(Collections.singletonList("respawn"),
            this.executor.tabComplete(this.player, "mountain", new String[] {"RE"}));

        Player partial = mock(Player.class);
        when(partial.hasPermission(anyString()))
            .thenAnswer(invocation -> "lazarus.mountain.delete".equals(invocation.getArgument(0)));
        assertEquals(Arrays.asList("delete", "list"),
            this.executor.tabComplete(partial, "mountain", new String[] {""}));

        this.executor.disable();

        this.execute(this.player, "list");
        assertEquals(Collections.singletonList("PNOT_FOUND list"), this.playerMessages);
        assertEquals(Collections.emptyList(),
            this.executor.tabComplete(this.player, "mountain", new String[] {""}));
    }
}
