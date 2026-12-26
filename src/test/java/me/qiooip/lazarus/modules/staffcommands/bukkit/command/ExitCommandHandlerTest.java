package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffWorld;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExitCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffWorld world = new FakeStaffWorld();
    private final ExitCommandHandler handler = new ExitCommandHandler(this.messages, this.formatting, this.world);

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestSender console = TestSender.console();
        assertTrue(this.handler.execute(console.sender(), "exit", new String[0]));
        assertEquals(Arrays.asList("P:PLAYERS_ONLY"), console.messages());
        assertTrue(this.world.trace.isEmpty());
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "exit", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void noArgumentsTargetsEndAndReportsMissingExit() {
        this.formatting.environmentNames.put(Environment.THE_END, "EndName");
        TestSender sender = TestSender.player("Player", "lazarus.exit");
        assertTrue(this.handler.execute(sender.sender(), "exit", new String[0]));
        assertEquals(Arrays.asList("worldExit:THE_END"), this.world.trace);
        assertEquals(Arrays.asList("P:EXIT_MISSING:EndName"), sender.messages());
    }

    @Test
    void netherArgumentTargetsNetherIgnoringCase() {
        this.formatting.environmentNames.put(Environment.NETHER, "NetherName");
        TestSender sender = TestSender.player("Player", "lazarus.exit");
        this.handler.execute(sender.sender(), "exit", new String[] { "NeThEr" });
        assertEquals(Arrays.asList("worldExit:NETHER"), this.world.trace);
        assertEquals(Arrays.asList("P:EXIT_MISSING:NetherName"), sender.messages());
    }

    @Test
    void unknownArgumentStillTargetsEnd() {
        this.formatting.environmentNames.put(Environment.THE_END, "EndName");
        TestSender sender = TestSender.player("Player", "lazarus.exit");
        this.handler.execute(sender.sender(), "exit", new String[] { "overworld" });
        assertEquals(Arrays.asList("worldExit:THE_END"), this.world.trace);
        assertEquals(Arrays.asList("P:EXIT_MISSING:EndName"), sender.messages());
    }

    @Test
    void existingExitTeleportsAndReportsSuccessOnlyWhenTeleportReturnsTrue() {
        this.formatting.environmentNames.put(Environment.THE_END, "EndName");
        Location exit = new Location(mock(World.class), 10, 20, 30);
        this.world.exits.put(Environment.THE_END, exit);
        TestSender sender = TestSender.player("Player", "lazarus.exit");
        when(sender.player().teleport(exit)).thenReturn(true, false);

        this.handler.execute(sender.sender(), "exit", new String[0]);
        assertEquals(Arrays.asList("P:EXIT_TP:EndName"), sender.messages());
        verify(sender.player()).teleport(exit);

        sender.clearMessages();
        this.handler.execute(sender.sender(), "exit", new String[0]);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.exit").sender(), "exit", new String[] { "" }));
    }
}
