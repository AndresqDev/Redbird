package me.qiooip.lazarus.modules.salvage.bukkit.command;

import me.qiooip.lazarus.modules.salvage.api.SalvageApi;
import me.qiooip.lazarus.modules.salvage.api.SalvageMessage;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageItems;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageMessages;
import me.qiooip.lazarus.modules.salvage.support.FakeSalvageServer;
import me.qiooip.lazarus.modules.salvage.support.TestConsoleSender;
import me.qiooip.lazarus.modules.salvage.support.TestSalvagePlayer;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SalvageCommandTest {

    private SalvageApi api;
    private FakeSalvageMessages messages;
    private FakeSalvageItems items;
    private FakeSalvageServer server;
    private SalvageCommandHandler handler;
    private TestSalvagePlayer player;
    private ItemStack sword;

    @BeforeEach
    void setUp() {
        this.api = mock(SalvageApi.class);
        this.messages = new FakeSalvageMessages();
        this.items = new FakeSalvageItems();
        this.server = new FakeSalvageServer();
        this.handler = new SalvageCommandHandler(this.api, this.messages, this.items, this.server);
        this.player = new TestSalvagePlayer("Player").permission("lazarus.salvage");
        this.sword = mock(ItemStack.class);
        when(this.sword.getType()).thenReturn(Material.DIAMOND_SWORD);
        this.player.itemInHand(this.sword);
    }

    @Test
    void consoleRejectedBeforePermissionOrItems() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "salvage", new String[0]));
        assertEquals(Collections.singletonList("P" + SalvageMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.items.salvageableChecked.isEmpty());
    }

    @Test
    void remoteDeniedWithoutPermissionAndCastWithPermission() {
        CommandSender remote = mock(CommandSender.class);
        java.util.List<String> remoteMessages = new java.util.ArrayList<>();
        when(remote.hasPermission("lazarus.salvage")).thenReturn(false);
        org.mockito.Mockito.doAnswer(invocation -> {
            remoteMessages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(org.mockito.ArgumentMatchers.anyString());
        assertTrue(this.handler.execute(remote, "salvage", new String[0]));
        assertEquals(Collections.singletonList("P" + SalvageMessage.COMMANDS_NO_PERMISSION),
            remoteMessages);
        verifyNoInteractions(this.api);

        CommandSender permitted = mock(CommandSender.class);
        when(permitted.hasPermission("lazarus.salvage")).thenReturn(true);
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(permitted, "salvage", new String[0]));
        verifyNoInteractions(this.api);
    }

    @Test
    void playerWithoutPermissionDeniedBeforeItemCheck() {
        TestSalvagePlayer denied = new TestSalvagePlayer("Denied");
        this.handler.execute(denied.asPlayer(), "salvage", new String[0]);
        assertEquals(Collections.singletonList("P" + SalvageMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.api);
        assertTrue(this.items.salvageableChecked.isEmpty());
    }

    @Test
    void nonSalvageableItemSendsMessageWithoutCallingApi() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "salvage", new String[0]));
        assertEquals(Collections.singletonList(Material.DIAMOND_SWORD),
            this.items.salvageableChecked);
        assertEquals(Collections.singletonList("P" + SalvageMessage.SALVAGE_NOT_SALVAGEABLE),
            this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void salvageableItemCallsApiIgnoringArgs() {
        this.items.salvageable.add(Material.DIAMOND_SWORD);
        assertTrue(this.handler.execute(this.player.asPlayer(), "salvage",
            new String[]{"ignored"}));
        verify(this.api).handleSalvage(this.player.asPlayer());
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void tabCompletionRequiresPermissionAndListsOnlinePlayers() {
        TestSalvagePlayer viewer = this.player;
        TestSalvagePlayer bob = new TestSalvagePlayer("bob");
        TestSalvagePlayer alice = new TestSalvagePlayer("Alice");
        this.server.onlinePlayers.addAll(Arrays.asList(bob.asPlayer(), alice.asPlayer()));
        when(viewer.asPlayer().canSee(bob.asPlayer())).thenReturn(true);
        when(viewer.asPlayer().canSee(alice.asPlayer())).thenReturn(true);

        assertTrue(this.handler.tabComplete(new TestSalvagePlayer("Denied").asPlayer(),
            "salvage", new String[]{""}).isEmpty());
        assertTrue(this.handler.tabComplete(viewer.asPlayer(), "salvage", new String[0]).isEmpty());
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(viewer.asPlayer(),
            "salvage", new String[]{""}));
        assertEquals(Collections.singletonList("bob"), this.handler.tabComplete(viewer.asPlayer(),
            "salvage", new String[]{"arg", "B"}));
        assertEquals(Arrays.asList("Alice", "bob"), this.handler.tabComplete(
            new TestConsoleSender("lazarus.salvage"), "salvage", new String[]{""}));
    }
}
