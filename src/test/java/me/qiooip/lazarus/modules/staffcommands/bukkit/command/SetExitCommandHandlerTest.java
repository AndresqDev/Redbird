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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SetExitCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffWorld world = new FakeStaffWorld();
    private final SetExitCommandHandler handler = new SetExitCommandHandler(this.messages, this.formatting,
        this.world);

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestSender console = TestSender.console();
        assertTrue(this.handler.execute(console.sender(), "setexit", new String[0]));
        assertEquals(Arrays.asList("P:PLAYERS_ONLY"), console.messages());
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "setexit", new String[] { "nether" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void noArgumentsOrUnknownSubcommandSendUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.setexit");
        this.handler.execute(sender.sender(), "setexit", new String[0]);
        this.handler.execute(sender.sender(), "setexit", new String[] { "overworld" });
        assertEquals(Arrays.asList("SET_EXIT_USAGE_1", "SET_EXIT_USAGE_2", "SET_EXIT_USAGE_1",
            "SET_EXIT_USAGE_2"), sender.messages());
        assertTrue(this.world.trace.isEmpty());
    }

    @Test
    void netherExitUpdatesMapFiresEventMessagesThenPersists() {
        TestSender sender = this.configurePlayer(Environment.NORMAL, "WorldName");
        List<String> trace = this.world.trace;
        doAnswer(invocation -> {
            sender.messages().add(invocation.getArgument(0));
            trace.add("message");
            return null;
        }).when(sender.player()).sendMessage(anyString());

        assertTrue(this.handler.execute(sender.sender(), "setexit", new String[] { "NeThEr" }));

        assertEquals(Arrays.asList("setWorldExit:NETHER", "fireExitSet:NETHER", "message", "saveExit:NETHER"),
            trace);
        Location location = sender.player().getLocation();
        assertSame(location, this.world.exits.get(Environment.NETHER));
        assertSame(sender.player(), this.world.lastExitPlayer);
        assertSame(location, this.world.savedExits.get("NETHER"));
        assertEquals(Arrays.asList("P:SET_EXIT:Nether:WorldName:10:20:30"), sender.messages());
    }

    @Test
    void endExitUsesEndKeyAndEnvironment() {
        TestSender sender = this.configurePlayer(Environment.NETHER, "NetherName");
        assertTrue(this.handler.execute(sender.sender(), "setexit", new String[] { "END" }));

        assertEquals(Arrays.asList("setWorldExit:THE_END", "fireExitSet:THE_END", "saveExit:END"),
            this.world.trace);
        assertSame(sender.player().getLocation(), this.world.exits.get(Environment.THE_END));
        assertEquals(Arrays.asList("P:SET_EXIT:End:NetherName:10:20:30"), sender.messages());
    }

    private TestSender configurePlayer(Environment environment, String worldName) {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(environment);
        this.formatting.worldNames.put(world, worldName);
        Location location = new Location(world, 10.5D, 20.0D, 30.5D);
        TestSender sender = TestSender.player("Player", "lazarus.setexit");
        when(sender.player().getWorld()).thenReturn(world);
        when(sender.player().getLocation()).thenReturn(location);
        return sender;
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.setexit").sender(), "setexit", new String[] { "" }));
    }
}
