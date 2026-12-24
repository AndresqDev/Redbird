package me.qiooip.lazarus.modules.staff.bukkit.command;

import me.qiooip.lazarus.modules.staff.api.StaffModeApi;
import me.qiooip.lazarus.modules.staff.api.VanishApi;
import me.qiooip.lazarus.modules.staff.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staff.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staff.support.FakeStaffPlayers;
import me.qiooip.lazarus.modules.staff.support.TestConsoleSender;
import me.qiooip.lazarus.modules.staff.support.TestStaffPlayer;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class StaffCommandsTest {

    private FakeStaffMessages messages;
    private FakeStaffPlayers players;
    private FakeStaffBroadcasts broadcasts;
    private StaffModeApi modeApi;
    private VanishApi vanishApi;
    private TestStaffPlayer admin;
    private TestStaffPlayer target;
    private TestConsoleSender console;
    private StaffModeCommand staffModeCommand;
    private VanishCommand vanishCommand;
    private HideStaffCommand hideStaffCommand;
    private InventoryInspectCommand inventoryInspectCommand;
    private RandomTeleportCommand randomTeleportCommand;

    @BeforeEach
    void setUp() {
        World world = mock(World.class);
        this.messages = new FakeStaffMessages();
        this.players = new FakeStaffPlayers();
        this.broadcasts = new FakeStaffBroadcasts();
        this.modeApi = mock(StaffModeApi.class);
        this.vanishApi = mock(VanishApi.class);
        this.admin = new TestStaffPlayer("Admin", world).permission("lazarus.staffmode")
            .permission("lazarus.vanish").permission("lazarus.hidestaff")
            .permission("lazarus.invinspect").permission("lazarus.randomteleport");
        this.target = new TestStaffPlayer("Target", world);
        this.players.add(this.admin);
        this.players.add(this.target);
        this.console = new TestConsoleSender();
        this.staffModeCommand = new StaffModeCommand(this.messages, this.modeApi, this.players, this.broadcasts);
        this.vanishCommand = new VanishCommand(this.messages, this.vanishApi, this.players, this.broadcasts);
        this.hideStaffCommand = new HideStaffCommand(this.messages, this.vanishApi);
        this.inventoryInspectCommand = new InventoryInspectCommand(this.messages, this.modeApi, this.players);
        this.randomTeleportCommand = new RandomTeleportCommand(this.messages, this.modeApi);
    }

    @Test
    void staffModeCommandUsagePermissionsAndSelfToggle() {
        this.staffModeCommand.execute(this.console, "staffmode", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.console.getMessages());

        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.staffmode");
        this.staffModeCommand.execute(permittedConsole, "staffmode", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());

        TestStaffPlayer noPermission = new TestStaffPlayer("Plain", this.admin.getWorld());
        this.staffModeCommand.execute(noPermission.asPlayer(), "staffmode", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());

        this.staffModeCommand.execute(this.admin.asPlayer(), "staffmode", new String[0]);

        verify(this.modeApi).toggleStaffMode(this.admin.asPlayer());
        assertTrue(this.admin.messages().isEmpty());
        assertTrue(this.broadcasts.sent.isEmpty());
    }

    @Test
    void staffModeCommandTargetChecksPermissionLookupAndBroadcastsEnabledDisabled() {
        this.staffModeCommand.execute(this.admin.asPlayer(), "staffmode", new String[] {"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.admin.messages());
        this.admin.clearMessages();

        this.admin.permission("lazarus.staffmode.others");
        this.staffModeCommand.execute(this.admin.asPlayer(), "staffmode", new String[] {"Ghost"});
        assertEquals(Collections.singletonList("PNOT_ONLINE Ghost"), this.admin.messages());
        this.admin.clearMessages();

        when(this.modeApi.isInStaffMode(this.target.asPlayer())).thenReturn(true);
        this.staffModeCommand.execute(this.admin.asPlayer(), "staffmode", new String[] {"Target", "extra"});
        verify(this.modeApi).toggleStaffMode(this.target.asPlayer());
        assertEquals(1, this.broadcasts.sent.size());
        assertEquals("PENABLED_OTHERS Admin Target", this.broadcasts.sent.get(0).message);
        assertEquals("lazarus.staff", this.broadcasts.sent.get(0).permission);

        when(this.modeApi.isInStaffMode(this.target.asPlayer())).thenReturn(false);
        this.staffModeCommand.execute(this.admin.asPlayer(), "staffmode", new String[] {"Target"});
        assertEquals(2, this.broadcasts.sent.size());
        assertEquals("PDISABLED_OTHERS Admin Target", this.broadcasts.sent.get(1).message);

        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.staffmode", "lazarus.staffmode.others");
        when(this.modeApi.isInStaffMode(this.target.asPlayer())).thenReturn(true);
        permittedConsole.clearMessages();
        this.staffModeCommand.execute(permittedConsole, "staffmode", new String[] {"Target"});
        assertEquals(3, this.broadcasts.sent.size());
        assertEquals("PENABLED_OTHERS Console Target", this.broadcasts.sent.get(2).message);
    }

    @Test
    void vanishCommandSelfBuildAndTargetBranches() {
        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[0]);
        verify(this.vanishApi).toggleVanish(this.admin.asPlayer());

        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[] {"BUILD"});
        verify(this.vanishApi).toggleVanishBuild(this.admin.asPlayer());

        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[] {"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.admin.messages());
        this.admin.clearMessages();

        this.admin.permission("lazarus.vanish.others");
        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[] {"Ghost"});
        assertEquals(Collections.singletonList("PNOT_ONLINE Ghost"), this.admin.messages());
        this.admin.clearMessages();

        when(this.vanishApi.isVanished(this.target.asPlayer())).thenReturn(true);
        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[] {"Target"});
        verify(this.vanishApi).toggleVanish(this.target.asPlayer());
        assertEquals("PENABLED_OTHERS Admin Target", this.broadcasts.sent.get(0).message);
        assertEquals("lazarus.staff", this.broadcasts.sent.get(0).permission);

        when(this.vanishApi.isVanished(this.target.asPlayer())).thenReturn(false);
        this.vanishCommand.execute(this.admin.asPlayer(), "vanish", new String[] {"Target"});
        assertEquals("PDISABLED_OTHERS Admin Target", this.broadcasts.sent.get(1).message);

        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.vanish");
        this.vanishCommand.execute(permittedConsole, "vanish", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());
        permittedConsole.clearMessages();
        this.vanishCommand.execute(permittedConsole, "vanish", new String[] {"build"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());
        permittedConsole.clearMessages();
        this.vanishCommand.execute(permittedConsole, "vanish", new String[] {"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), permittedConsole.getMessages());
    }

    @Test
    void vanishCommandConsoleWithoutPermissionAndPlayerPermissionDenial() {
        this.vanishCommand.execute(this.console, "vanish", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), this.console.getMessages());

        TestStaffPlayer noPermission = new TestStaffPlayer("Plain", this.admin.getWorld());
        this.vanishCommand.execute(noPermission.asPlayer(), "vanish", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());
        verifyNoInteractions(this.vanishApi);
    }

    @Test
    void hideStaffCommandValidatesPlayerOnlyAndPermission() {
        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.hidestaff");
        this.hideStaffCommand.execute(permittedConsole, "hidestaff", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());

        TestStaffPlayer noPermission = new TestStaffPlayer("Plain", this.admin.getWorld());
        this.hideStaffCommand.execute(noPermission.asPlayer(), "hidestaff", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());

        this.hideStaffCommand.execute(this.admin.asPlayer(), "hidestaff", new String[0]);
        verify(this.vanishApi).toggleHideStaff(this.admin.asPlayer());
    }

    @Test
    void inventoryInspectCommandUsageLookupAndDelegation() {
        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.invinspect");
        this.inventoryInspectCommand.execute(permittedConsole, "inventoryinspect", new String[] {"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());

        TestStaffPlayer noPermission = new TestStaffPlayer("Plain", this.admin.getWorld());
        this.inventoryInspectCommand.execute(noPermission.asPlayer(), "inventoryinspect", new String[] {"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());

        this.inventoryInspectCommand.execute(this.admin.asPlayer(), "inventoryinspect", new String[0]);
        assertEquals(Collections.singletonList("PINVENTORY_INSPECT_USAGE"), this.admin.messages());
        this.admin.clearMessages();

        this.inventoryInspectCommand.execute(this.admin.asPlayer(), "inventoryinspect", new String[] {"Ghost"});
        assertEquals(Collections.singletonList("PNOT_ONLINE Ghost"), this.admin.messages());
        this.admin.clearMessages();

        this.inventoryInspectCommand.execute(this.admin.asPlayer(), "inventoryinspect",
            new String[] {"Target", "extra"});
        verify(this.modeApi).inventoryInspect(this.admin.asPlayer(), this.target.asPlayer());
    }

    @Test
    void randomTeleportCommandValidatesAndDelegates() {
        TestConsoleSender permittedConsole = new TestConsoleSender("lazarus.randomteleport");
        this.randomTeleportCommand.execute(permittedConsole, "randomteleport", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), permittedConsole.getMessages());

        TestStaffPlayer noPermission = new TestStaffPlayer("Plain", this.admin.getWorld());
        this.randomTeleportCommand.execute(noPermission.asPlayer(), "randomteleport", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_NO_PERMISSION"), noPermission.messages());

        this.randomTeleportCommand.execute(this.admin.asPlayer(), "randomteleport", new String[] {"ignored"});
        verify(this.modeApi).randomTeleport(this.admin.asPlayer());
    }

    @Test
    void allCommandsReturnNoTabCompletions() {
        assertNull(this.staffModeCommand.tabComplete(this.admin.asPlayer(), "staffmode", new String[0]));
        assertNull(this.vanishCommand.tabComplete(this.admin.asPlayer(), "vanish", new String[0]));
        assertNull(this.hideStaffCommand.tabComplete(this.admin.asPlayer(), "hidestaff", new String[0]));
        assertNull(this.inventoryInspectCommand.tabComplete(this.admin.asPlayer(), "inventoryinspect", new String[0]));
        assertNull(this.randomTeleportCommand.tabComplete(this.admin.asPlayer(), "randomteleport", new String[0]));
    }
}
