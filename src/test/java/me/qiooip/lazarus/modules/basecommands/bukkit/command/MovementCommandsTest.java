package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsWorld;
import org.bukkit.Location;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementCommandsTest extends BaseCommandsTestSupport {

    @Test
    void speedUsesFlyingStateBeforeValidationAndLimitsTen() {
        SpeedCommandHandler handler = new SpeedCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "speed", new String[]{"5"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "speed", new String[]{"5"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.speed");
        handler.execute(player.asPlayer(), "speed", new String[0]);
        assertEquals(Collections.singletonList("PSPEED_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "speed", new String[]{"5", "extra"});
        assertEquals(0.5F, player.walkSpeed, 0.0001F);
        assertEquals(0.1F, player.flySpeed, 0.0001F);
        assertEquals(Collections.singletonList(message("SPEED walk 5")), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "speed", new String[]{"-3"});
        assertEquals(0.3F, player.walkSpeed, 0.0001F);
        assertEquals(Collections.singletonList(message("SPEED walk 3")), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "speed", new String[]{"11"});
        assertEquals(Collections.singletonList("PSPEED_LIMIT_REACHED"), player.messages());
        assertEquals(0.3F, player.walkSpeed, 0.0001F);

        player.clearMessages();
        handler.execute(player.asPlayer(), "speed", new String[]{"10"});
        assertEquals(1.0F, player.walkSpeed, 0.0001F);
        assertEquals(Collections.singletonList(message("SPEED walk 10")), player.messages());

        player.clearMessages();
        player.flying = true;
        handler.execute(player.asPlayer(), "speed", new String[]{"4"});
        assertEquals(0.4F, player.flySpeed, 0.0001F);
        assertEquals(1.0F, player.walkSpeed, 0.0001F);
        assertEquals(Collections.singletonList(message("SPEED fly 4")), player.messages());

        player.clearMessages();
        player.flying = false;
        handler.execute(player.asPlayer(), "speed", new String[]{"abc"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), player.messages());
        assertEquals(1.0F, player.walkSpeed, 0.0001F);
    }

    @Test
    void teleportAllExcludesSelfAndSkipsFailedTeleports() {
        TeleportAllCommandHandler handler = new TeleportAllCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "teleportall", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "teleportall", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.teleportall");
        FakeBaseCommandsPlayer first = this.join("First");
        FakeBaseCommandsPlayer failed = this.join("Failed");
        FakeBaseCommandsPlayer third = this.join("Third");
        failed.teleportResult = false;
        player.clearMessages();
        handler.execute(player.asPlayer(), "tpall", new String[]{"ignored"});
        assertEquals(Collections.singletonList(player.asPlayer()), first.teleportedTargets);
        assertEquals(Collections.singletonList(player.asPlayer()), failed.teleportedTargets);
        assertEquals(Collections.singletonList(player.asPlayer()), third.teleportedTargets);
        assertTrue(player.teleportedTargets.isEmpty());
        assertEquals(Collections.singletonList(message("TELEPORTED Player")), first.messages());
        assertTrue(failed.messages().isEmpty());
        assertEquals(Collections.singletonList(message("TELEPORTED Player")), third.messages());
        assertEquals(Collections.singletonList("PTELEPORT_ALL_MESSAGE"), player.messages());
    }

    @Test
    void teleportAndTeleportHereUseEntityTeleportResults() {
        TeleportCommandHandler teleport = new TeleportCommandHandler(this.context());
        TeleportHereCommandHandler here = new TeleportHereCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        teleport.execute(console.asConsole(), "teleport", new String[]{"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());
        console.clearMessages();
        here.execute(console.asConsole(), "teleporthere", new String[]{"Target"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer player = this.join("Player")
            .permission("lazarus.teleport").permission("lazarus.teleporthere");
        FakeBaseCommandsPlayer target = this.join("Target");
        target.location(12.5D, 70.0D, -4.5D);

        teleport.execute(player.asPlayer(), "tp", new String[0]);
        assertEquals(Collections.singletonList("PTELEPORT_USAGE"), player.messages());
        player.clearMessages();
        teleport.execute(player.asPlayer(), "tp", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")), player.messages());
        player.clearMessages();
        teleport.execute(player.asPlayer(), "tp", new String[]{"Target", "extra"});
        assertEquals(Collections.singletonList(message("TELEPORTED Target")),
            player.messages());
        assertEquals(12.5D, player.location.getX());
        assertEquals(70.0D, player.location.getY());
        assertEquals(-4.5D, player.location.getZ());
        assertEquals(Collections.singletonList(target.asPlayer()), player.teleportedTargets);

        player.clearMessages();
        player.teleportResult = false;
        teleport.execute(player.asPlayer(), "teleport", new String[]{"Target"});
        assertTrue(player.messages().isEmpty());
        assertEquals(2, player.teleportedTargets.size());

        player.clearMessages();
        target.clearMessages();
        here.execute(player.asPlayer(), "tphere", new String[0]);
        assertEquals(Collections.singletonList("PTELEPORT_HERE_USAGE"), player.messages());
        player.clearMessages();
        here.execute(player.asPlayer(), "tphere", new String[]{"Ghost"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")), player.messages());
        player.clearMessages();
        target.clearMessages();
        target.teleportResult = false;
        here.execute(player.asPlayer(), "s", new String[]{"Target"});
        assertTrue(target.messages().isEmpty());
        assertTrue(player.messages().isEmpty());
        assertEquals(Collections.singletonList(player.asPlayer()), target.teleportedTargets);

        target.clearMessages();
        player.clearMessages();
        target.teleportResult = true;
        here.execute(player.asPlayer(), "teleporthere", new String[]{"Target", "extra"});
        assertEquals(Collections.singletonList(message("TELEPORTED Player")),
            target.messages());
        assertEquals(Collections.singletonList(message("TP_HERE Target")),
            player.messages());
        assertEquals(2, target.teleportedTargets.size());
    }

    @Test
    void teleportPositionValidatesBoundsTypoPermissionAndAddsHalfBlock() {
        TeleportPositionCommandHandler handler = new TeleportPositionCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "teleportposition",
            new String[]{"1", "2", "3"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer wrongPermission = this.join("Wrong")
            .permission("lazarus.teleportposition");
        handler.execute(wrongPermission.asPlayer(), "teleportposition",
            new String[]{"1", "2", "3"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"),
            wrongPermission.messages());

        FakeBaseCommandsPlayer player = this.join("Player")
            .permission("lazarus.teleporposition");
        handler.execute(player.asPlayer(), "tppos", new String[]{"1", "2"});
        assertEquals(Collections.singletonList("PTELEPORT_POSITION_USAGE"),
            player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "tppos", new String[]{"a", "2", "3"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "tppos", new String[]{"1", "b", "3"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "tppos", new String[]{"1", "2", "c"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "teleportpos",
            new String[]{"30000000", "2", "3"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            player.messages());
        player.clearMessages();
        handler.execute(player.asPlayer(), "teleportpos",
            new String[]{"1", "2", "-30000000"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"),
            player.messages());
        assertTrue(player.teleportedLocations.isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "tppos", new String[]{"10", "64", "-20", "extra"});
        assertEquals(1, player.teleportedLocations.size());
        Location teleported = player.teleportedLocations.get(0);
        assertEquals(10.5D, teleported.getX());
        assertEquals(64.0D, teleported.getY());
        assertEquals(-19.5D, teleported.getZ());
        assertEquals(Collections.singletonList(message("TP_POS 10 64 -20")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "tppos",
            new String[]{"1", "30000000", "3"});
        assertEquals(2, player.teleportedLocations.size());
        assertEquals(30000000.0D, player.teleportedLocations.get(1).getY());
        assertEquals(Collections.singletonList(message("TP_POS 1 30000000 3")),
            player.messages());

        player.clearMessages();
        player.teleportResult = false;
        handler.execute(player.asPlayer(), "tppos", new String[]{"1", "2", "3"});
        assertTrue(player.messages().isEmpty());
        assertEquals(3, player.teleportedLocations.size());

        player.clearMessages();
        player.teleportResult = true;
        handler.execute(player.asPlayer(), "tppos",
            new String[]{"-2147483648", "2", "3"});
        assertEquals(4, player.teleportedLocations.size());
        assertEquals(Collections.singletonList(message("TP_POS -2147483648 2 3")),
            player.messages());
    }

    @Test
    void topUsesHighestBlockAndRepeatedLocationGetters() {
        TopCommandHandler handler = new TopCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "top", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "top", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.top");
        player.location = new Location(this.world.asWorld(), 10.5D, 64.0D, -3.5D, 90.0F, 15.0F);
        this.world.highestLocation = new Location(this.world.asWorld(), 5.0D, 80.0D, 7.0D);
        player.getLocationCalls = 0;
        handler.execute(player.asPlayer(), "top", new String[]{"ignored"});
        assertEquals(3, player.getLocationCalls);
        assertEquals(1, player.teleportedLocations.size());
        Location teleported = player.teleportedLocations.get(0);
        assertEquals(5.5D, teleported.getX());
        assertEquals(80.0D, teleported.getY());
        assertEquals(7.5D, teleported.getZ());
        assertEquals(90.0F, teleported.getYaw());
        assertEquals(15.0F, teleported.getPitch());
        assertEquals(Collections.singletonList("PTOP_COMMAND_MESSAGE"), player.messages());

        player.clearMessages();
        player.teleportResult = false;
        handler.execute(player.asPlayer(), "top", new String[0]);
        assertTrue(player.messages().isEmpty());
        assertEquals(2, player.teleportedLocations.size());
        assertEquals(6, player.getLocationCalls);
    }

    @Test
    void worldResolvesNumericNamesAndPreservesExceptions() {
        WorldCommandHandler handler = new WorldCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "world", new String[]{"0"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "world", new String[]{"0"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.world");
        handler.execute(player.asPlayer(), "world", new String[0]);
        assertEquals(Collections.singletonList("PWORLD_COMMAND_USAGE"), player.messages());
        assertTrue(player.teleportedLocations.isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"0", "extra"});
        assertEquals(1, player.teleportedLocations.size());
        assertSame(this.world.asWorld(), player.teleportedLocations.get(0).getWorld());
        assertTrue(player.messages().isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"99"});
        assertEquals(Collections.singletonList(message("NO_WORLD 99")), player.messages());
        assertEquals(1, player.teleportedLocations.size());

        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"world"});
        assertEquals(2, player.teleportedLocations.size());
        assertSame(this.world.asWorld(), player.teleportedLocations.get(1).getWorld());
        assertTrue(player.messages().isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"missing"});
        assertEquals(Collections.singletonList(message("NO_WORLD missing")), player.messages());
        assertEquals(2, player.teleportedLocations.size());

        FakeBaseCommandsWorld nether = new FakeBaseCommandsWorld("world_nether");
        nether.environment = org.bukkit.World.Environment.NETHER;
        this.fixture.server.worlds.add(nether.asWorld());
        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"-1"});
        assertEquals(3, player.teleportedLocations.size());
        assertSame(nether.asWorld(), player.teleportedLocations.get(2).getWorld());

        player.clearMessages();
        handler.execute(player.asPlayer(), "world", new String[]{"world_nether"});
        assertEquals(4, player.teleportedLocations.size());
        assertSame(nether.asWorld(), player.teleportedLocations.get(3).getWorld());

        assertThrows(IndexOutOfBoundsException.class, () ->
            handler.execute(player.asPlayer(), "world", new String[]{"-2147483648"}));
    }
}
