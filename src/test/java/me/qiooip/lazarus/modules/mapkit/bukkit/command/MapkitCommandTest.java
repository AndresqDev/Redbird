package me.qiooip.lazarus.modules.mapkit.bukkit.command;

import me.qiooip.lazarus.modules.mapkit.api.MapkitApi;
import me.qiooip.lazarus.modules.mapkit.api.MapkitMessage;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitMessages;
import me.qiooip.lazarus.modules.mapkit.support.FakeMapkitServer;
import me.qiooip.lazarus.modules.mapkit.support.TestConsoleSender;
import me.qiooip.lazarus.modules.mapkit.support.TestMapkitPlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.Inventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MapkitCommandTest {

    private MapkitApi api;
    private FakeMapkitMessages messages;
    private FakeMapkitServer server;
    private MapkitCommandHandler handler;
    private Inventory inventory;
    private TestMapkitPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(MapkitApi.class);
        this.messages = new FakeMapkitMessages();
        this.server = new FakeMapkitServer();
        this.handler = new MapkitCommandHandler(this.api, this.messages, this.server);
        this.inventory = mock(Inventory.class);
        when(this.api.getMapkitInventory()).thenReturn(this.inventory);
        this.player = new TestMapkitPlayer("Player").permission("lazarus.mapkit");
    }

    @Test
    void consoleRejectedBeforePermissionOrInventory() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "mapkit", new String[]{"edit"}));
        assertEquals(Collections.singletonList("P" + MapkitMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.player.opened().isEmpty());
    }

    @Test
    void remoteDeniedWithoutPermissionAndCastWithPermission() {
        CommandSender remote = mock(CommandSender.class);
        List<String> remoteMessages = new ArrayList<>();
        when(remote.hasPermission("lazarus.mapkit")).thenReturn(false);
        doAnswer(invocation -> {
            remoteMessages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());
        assertTrue(this.handler.execute(remote, "mapkit", new String[0]));
        assertEquals(Collections.singletonList("P" + MapkitMessage.COMMANDS_NO_PERMISSION),
            remoteMessages);
        verifyNoInteractions(this.api);

        CommandSender permitted = mock(CommandSender.class);
        when(permitted.hasPermission("lazarus.mapkit")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(permitted, "mapkit", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void playerWithoutPermissionDeniedBeforeEditOrOpen() {
        TestMapkitPlayer denied = new TestMapkitPlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "mapkit", new String[]{"edit"}));
        assertEquals(Collections.singletonList("P" + MapkitMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.api);
        assertTrue(denied.opened().isEmpty());
    }

    @Test
    void editWithoutEditPermissionIsDeniedAndDoesNotOpen() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "mapkit", new String[]{"edit"}));
        assertEquals(Collections.singletonList("P" + MapkitMessage.COMMANDS_NO_PERMISSION),
            this.player.messages());
        verify(this.api, never()).setEditingMapkit(this.player.asPlayer());
        verify(this.api, never()).getMapkitInventory();
        assertTrue(this.player.opened().isEmpty());
    }

    @Test
    void exactEditArgumentEntersEditModeAndOpensInventoryCaseInsensitively() {
        this.player.permission("lazarus.mapkit.edit");
        assertTrue(this.handler.execute(this.player.asPlayer(), "mapkit", new String[]{"EDIT"}));
        verify(this.api).setEditingMapkit(this.player.asPlayer());
        assertEquals(Collections.singletonList(this.inventory), this.player.opened());
    }

    @Test
    void otherArgumentsAndExtraArgumentsOpenWithoutEditingAndIgnoreArgs() {
        this.player.permission("lazarus.mapkit.edit");
        assertTrue(this.handler.execute(this.player.asPlayer(), "mapkit", new String[0]));
        assertTrue(this.handler.execute(this.player.asPlayer(), "mapkit", new String[]{"edit", "extra"}));
        assertTrue(this.handler.execute(this.player.asPlayer(), "mapkit", new String[]{"anything"}));
        verify(this.api, never()).setEditingMapkit(this.player.asPlayer());
        assertEquals(Arrays.asList(this.inventory, this.inventory, this.inventory),
            this.player.opened());
    }

    @Test
    void tabCompletionRequiresPermissionAndUsesVisiblePlayersAndPrefix() {
        TestMapkitPlayer viewer = this.player;
        TestMapkitPlayer bob = new TestMapkitPlayer("bob");
        TestMapkitPlayer alice = new TestMapkitPlayer("Alice");
        TestMapkitPlayer hidden = new TestMapkitPlayer("Aaron");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer(),
            hidden.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(hidden.asPlayer())).thenReturn(false);

        assertTrue(this.handler.tabComplete(new TestMapkitPlayer("Denied").asPlayer(),
            "mapkit", new String[]{"e"}).isEmpty());
        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "mapkit", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "mapkit", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "mapkit", new String[]{"arg", "B"}));
        assertEquals(Arrays.asList("Aaron", "Alice", "bob"), this.handler.tabComplete(
            new TestConsoleSender("lazarus.mapkit"), "mapkit", new String[]{""}));
    }
}
