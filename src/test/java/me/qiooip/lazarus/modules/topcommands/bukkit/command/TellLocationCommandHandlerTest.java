package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsRole;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFactions;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestSender;
import me.qiooip.lazarus.modules.topcommands.support.TestWorld;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TellLocationCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsFactions factions;
    private FakeTopCommandsServer server;
    private FakeTopCommandsFormatter formatter;
    private TellLocationCommandHandler handler;
    private TestWorld world;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.factions = new FakeTopCommandsFactions();
        this.server = new FakeTopCommandsServer();
        this.formatter = new FakeTopCommandsFormatter();
        this.handler = new TellLocationCommandHandler(this.messages, this.scheduler,
            this.factions, this.server, this.formatter);
        this.world = new TestWorld("world", World.Environment.NORMAL);
    }

    private FakeTopCommandsFactions.FakeFaction assign(TestPlayer player) {
        FakeTopCommandsFactions.FakeFaction faction = this.factions.faction()
            .member(player.asPlayer(), TopCommandsRole.MEMBER);
        this.factions.assign(player.asPlayer(), faction);
        return faction;
    }

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.telllocation");
        assertTrue(this.handler.execute(console.asSender(), "telllocation", new String[0]));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());
        assertEquals(0, this.factions.playerFactionCalls);
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void permissionDeniedAndRemoteCast() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[0]));
        assertEquals(Collections.singletonList("PNO_PERM"), player.messages());

        TestSender remote = new TestSender().permission("lazarus.telllocation");
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote.asSender(), "telllocation", new String[0]));
    }

    @Test
    void playerWithoutFactionIsRejectedEvenWithArgumentsAndOthersPermission() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation")
            .permission("lazarus.telllocation.others");
        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[] {"Target"}));
        assertEquals(Collections.singletonList("FNO_FACTION"), player.messages());
        assertTrue(this.server.playerLookups.isEmpty());
    }

    @Test
    void factionBroadcastUsesPlayerLocationTwiceWithoutPrefix() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player);
        Location location = new Location(this.world.asWorld(), 10.5D, 64.0D, 20.5D);
        player.location(location);
        this.formatter.worldName = "World";
        this.formatter.locationName = "10, 64, 20";

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[0]));

        assertEquals(Collections.singletonList("TL:Player:World:10, 64, 20"), faction.messages);
        assertEquals(2, player.locationCalls());
        assertSame(location, this.formatter.worldLocations.get(0));
        assertSame(location, this.formatter.locationLocations.get(0));
        assertTrue(player.messages().isEmpty());
        assertTrue(this.server.playerLookups.isEmpty());
        assertEquals(0, this.factions.sameFactionCalls);
    }

    @Test
    void argumentsWithoutOthersPermissionAreIgnored() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player);
        player.location(new Location(this.world.asWorld(), 1.0D, 2.0D, 3.0D));
        this.formatter.locationName = "1, 2, 3";

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[] {"Admin"}));
        assertEquals(Collections.singletonList("TL:Player:World:1, 2, 3"), faction.messages);
        assertTrue(this.server.playerLookups.isEmpty());
    }

    @Test
    void offlineOtherPlayerSendsPlayerNotOnline() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation")
            .permission("lazarus.telllocation.others");
        this.assign(player);
        this.formatter.worldName = "World";
        this.formatter.locationName = "1, 2, 3";

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[] {"Ghost"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), player.messages());
        assertEquals(Collections.singletonList("Ghost"), this.server.playerLookups);
        assertEquals(0, this.factions.sameFactionCalls);
        assertEquals(0, player.locationCalls());
    }

    @Test
    void otherPlayerInDifferentFactionGetsUnprefixedMessage() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation")
            .permission("lazarus.telllocation.others");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player);
        TestPlayer target = new TestPlayer("Target");
        this.server.players.put("Target", target.asPlayer());

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[] {"Target"}));

        assertEquals(Collections.singletonList("NOT_IN_OTHERS:Target"), player.messages());
        assertEquals(1, this.factions.sameFactionCalls);
        assertTrue(faction.messages.isEmpty());
        assertEquals(0, player.locationCalls());
        assertTrue(this.formatter.worldLocations.isEmpty());
    }

    @Test
    void sameFactionOtherPlayerLocationIsSentOnlyToSender() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation")
            .permission("lazarus.telllocation.others");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player);
        TestPlayer target = new TestPlayer("Target");
        faction.member(target.asPlayer(), TopCommandsRole.LEADER);
        this.factions.assign(target.asPlayer(), faction);
        Location targetLocation = new Location(this.world.asWorld(), 30.5D, 70.0D, 40.5D);
        target.location(targetLocation);
        this.server.players.put("Target", target.asPlayer());
        this.formatter.worldName = "TargetWorld";
        this.formatter.locationName = "30, 70, 40";

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[] {"Target"}));

        assertEquals(Collections.singletonList("TL:Target:TargetWorld:30, 70, 40"),
            player.messages());
        assertTrue(faction.messages.isEmpty());
        assertEquals(2, target.locationCalls());
        assertEquals(0, player.locationCalls());
        assertSame(targetLocation, this.formatter.worldLocations.get(0));
        assertSame(targetLocation, this.formatter.locationLocations.get(0));
    }

    @Test
    void emptyArgumentsIgnoreOthersPermission() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.telllocation")
            .permission("lazarus.telllocation.others");
        FakeTopCommandsFactions.FakeFaction faction = this.assign(player);
        player.location(new Location(this.world.asWorld(), 4.0D, 5.0D, 6.0D));
        this.formatter.locationName = "4, 5, 6";

        assertTrue(this.handler.execute(player.asPlayer(), "telllocation", new String[0]));
        assertEquals(Collections.singletonList("TL:Player:World:4, 5, 6"), faction.messages);
        assertEquals(0, this.factions.sameFactionCalls);
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "telllocation",
            new String[0]));
    }
}
