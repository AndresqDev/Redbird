package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffWorld;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.World.Environment;
import org.junit.jupiter.api.Test;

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

class SetSpawnCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffWorld world = new FakeStaffWorld();
    private final SetSpawnCommandHandler handler = new SetSpawnCommandHandler(this.messages, this.formatting,
        this.world);

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestSender console = TestSender.console();
        assertTrue(this.handler.execute(console.sender(), "setspawn", new String[0]));
        assertEquals(Arrays.asList("P:PLAYERS_ONLY"), console.messages());
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "setspawn", new String[] { "world" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void noArgumentsOrUnknownSubcommandSendUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.setspawn");
        this.handler.execute(sender.sender(), "setspawn", new String[0]);
        this.handler.execute(sender.sender(), "setspawn", new String[] { "overworld" });
        assertEquals(Arrays.asList("SET_SPAWN_USAGE_1", "SET_SPAWN_USAGE_2", "SET_SPAWN_USAGE_1",
            "SET_SPAWN_USAGE_2"), sender.messages());
        assertTrue(this.world.trace.isEmpty());
    }

    @Test
    void wrongWorldSendsCapitalizedWorldNameInMessage() {
        TestSender sender = this.configurePlayer(Environment.NORMAL);
        this.handler.execute(sender.sender(), "setspawn", new String[] { "NeThEr" });

        assertEquals(Arrays.asList("P:SET_SPAWN_WORLD:Nether"), sender.messages());
        assertTrue(this.world.trace.isEmpty());
    }

    @Test
    void worldSpawnUpdatesMapFiresEventMessagesThenPersists() {
        TestSender sender = this.configurePlayer(Environment.NORMAL);
        List<String> trace = this.world.trace;
        doAnswer(invocation -> {
            sender.messages().add(invocation.getArgument(0));
            trace.add("message");
            return null;
        }).when(sender.player()).sendMessage(anyString());

        assertTrue(this.handler.execute(sender.sender(), "setspawn", new String[] { "WORLD" }));

        assertEquals(Arrays.asList("setWorldSpawn:NORMAL", "fireSpawnSet:NORMAL", "message", "saveSpawn:WORLD"),
            trace);
        Location location = sender.player().getLocation();
        assertSame(location, this.world.spawns.get(Environment.NORMAL));
        assertSame(sender.player(), this.world.lastSpawnPlayer);
        assertSame(location, this.world.savedSpawns.get("WORLD"));
        assertEquals(Arrays.asList("P:SET_SPAWN:World:15:20:25"), sender.messages());
    }

    @Test
    void netherAndEndSpawnsUseExpectedEnvironmentsAndKeys() {
        TestSender nether = this.configurePlayer(Environment.NETHER);
        assertTrue(this.handler.execute(nether.sender(), "setspawn", new String[] { "nether" }));
        assertEquals(Arrays.asList("P:SET_SPAWN:Nether:15:20:25"), nether.messages());
        assertSame(nether.player().getLocation(), this.world.savedSpawns.get("NETHER"));

        TestSender end = this.configurePlayer(Environment.THE_END);
        assertTrue(this.handler.execute(end.sender(), "setspawn", new String[] { "END" }));
        assertEquals(Arrays.asList("P:SET_SPAWN:End:15:20:25"), end.messages());
        assertSame(end.player().getLocation(), this.world.savedSpawns.get("END"));
        assertTrue(this.world.spawns.containsKey(Environment.NETHER));
        assertTrue(this.world.spawns.containsKey(Environment.THE_END));
    }

    private TestSender configurePlayer(Environment environment) {
        World world = mock(World.class);
        when(world.getEnvironment()).thenReturn(environment);
        Location location = new Location(world, 15.5D, 20.0D, 25.5D);
        TestSender sender = TestSender.player("Player", "lazarus.setspawn");
        when(sender.player().getWorld()).thenReturn(world);
        when(sender.player().getLocation()).thenReturn(location);
        return sender;
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.setspawn").sender(), "setspawn", new String[] { "" }));
    }
}
