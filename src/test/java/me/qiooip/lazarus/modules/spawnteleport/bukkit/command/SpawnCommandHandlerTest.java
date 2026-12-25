package me.qiooip.lazarus.modules.spawnteleport.bukkit.command;

import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportApi;
import me.qiooip.lazarus.modules.spawnteleport.api.SpawnTeleportSettings;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportMessages;
import me.qiooip.lazarus.modules.spawnteleport.support.FakeSpawnTeleportSettings;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpawnCommandHandlerTest {

    private SpawnTeleportApi api;
    private FakeSpawnTeleportSettings settings;
    private FakeSpawnTeleportMessages messages;
    private SpawnCommandHandler handler;
    private Player player;
    private World world;
    private Location normalSpawn;
    private Location netherSpawn;
    private Location endSpawn;

    @BeforeEach
    void setUp() {
        this.api = mock(SpawnTeleportApi.class);
        this.settings = new FakeSpawnTeleportSettings();
        this.messages = new FakeSpawnTeleportMessages();
        this.handler = new SpawnCommandHandler(this.api, this.settings, this.messages);
        this.player = mock(Player.class);
        this.world = mock(World.class);
        this.normalSpawn = new Location(this.world, 1, 64, 1);
        this.netherSpawn = new Location(this.world, 2, 64, 2);
        this.endSpawn = new Location(this.world, 3, 64, 3);
        this.settings.spawns.put(World.Environment.NORMAL, this.normalSpawn);
        this.settings.spawns.put(World.Environment.NETHER, this.netherSpawn);
        this.settings.spawns.put(World.Environment.THE_END, this.endSpawn);
        when(this.player.getName()).thenReturn("Player");
        doAnswer(invocation -> null).when(this.player).sendMessage(anyString());
        when(this.player.teleport(any(Location.class))).thenReturn(true);
    }

    @Test
    void consoleGetsPlayersOnlyMessageAndReturnsTrue() {
        ConsoleCommandSender console = mock(ConsoleCommandSender.class);
        assertTrue(this.handler.execute(console, "spawn", new String[0]));
        verify(console).sendMessage("PCOMMANDS_FOR_PLAYERS_ONLY");
        verify(this.api, never()).startSpawnCreditsTeleport(any(Player.class));
        verify(this.api, never()).startKitmapSpawnTeleport(any(Player.class));
    }

    @Test
    void regularPlayerStartsCreditsOrKitmapTeleportByLiveFlag() {
        when(this.player.hasPermission("lazarus.spawn")).thenReturn(false);
        this.settings.kitmapMode = false;
        assertTrue(this.handler.execute(this.player, "spawn", new String[0]));
        verify(this.api).startSpawnCreditsTeleport(this.player);
        verify(this.api, never()).startKitmapSpawnTeleport(this.player);

        this.settings.kitmapMode = true;
        assertTrue(this.handler.execute(this.player, "spawn", new String[] { "ignored", "extra" }));
        verify(this.api).startKitmapSpawnTeleport(this.player);
        verify(this.api).startSpawnCreditsTeleport(this.player);
        verify(this.player, never()).teleport(any(Location.class));
    }

    @Test
    void staffTeleportsImmediatelyByEnvironmentArgument() {
        when(this.player.hasPermission("lazarus.spawn")).thenReturn(true);
        assertTrue(this.handler.execute(this.player, "spawn", new String[0]));
        verify(this.player).teleport(this.normalSpawn);
        verify(this.player).sendMessage("Pteleported:world");

        assertTrue(this.handler.execute(this.player, "spawn", new String[] { "NETHER" }));
        verify(this.player).teleport(this.netherSpawn);
        verify(this.player).sendMessage("Pteleported:world_nether");

        assertTrue(this.handler.execute(this.player, "spawn", new String[] { "end", "extra" }));
        verify(this.player).teleport(this.endSpawn);
        verify(this.player).sendMessage("Pteleported:world_the_end");

        assertTrue(this.handler.execute(this.player, "spawn", new String[] { "unknown" }));
        verify(this.player, org.mockito.Mockito.times(2)).teleport(this.normalSpawn);
        verify(this.player, org.mockito.Mockito.times(2))
            .sendMessage("Pteleported:world");
        verify(this.api, never()).startSpawnCreditsTeleport(any(Player.class));
        verify(this.api, never()).startKitmapSpawnTeleport(any(Player.class));
    }

    @Test
    void staffMissingSpawnSendsConfiguredWorldNameWithoutTeleport() {
        when(this.player.hasPermission("lazarus.spawn")).thenReturn(true);
        this.settings.spawns.remove(World.Environment.NETHER);
        assertTrue(this.handler.execute(this.player, "spawn", new String[] { "nether" }));
        verify(this.player).sendMessage("Pmissing:world_nether");
        verify(this.player, never()).teleport(any(Location.class));
    }

    @Test
    void staffFailedTeleportSendsNoMessage() {
        when(this.player.hasPermission("lazarus.spawn")).thenReturn(true);
        when(this.player.teleport(any(Location.class))).thenReturn(false);
        assertTrue(this.handler.execute(this.player, "spawn", new String[0]));
        verify(this.player).teleport(this.normalSpawn);
        verify(this.player, never()).sendMessage(anyString());
    }

    @Test
    void tabCompleteReturnsNullAndExecuteIgnoresLabel() {
        CommandSender sender = mock(CommandSender.class);
        assertNull(this.handler.tabComplete(sender, "spawn", new String[0]));
        when(this.player.hasPermission("lazarus.spawn")).thenReturn(false);
        assertTrue(this.handler.execute(this.player, "other", new String[0]));
        verify(this.api).startSpawnCreditsTeleport(this.player);
    }
}
