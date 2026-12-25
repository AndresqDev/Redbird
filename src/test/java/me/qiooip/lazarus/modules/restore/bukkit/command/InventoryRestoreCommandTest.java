package me.qiooip.lazarus.modules.restore.bukkit.command;

import me.qiooip.lazarus.modules.restore.api.RestoreApi;
import me.qiooip.lazarus.modules.restore.api.RestoreMessage;
import me.qiooip.lazarus.modules.restore.support.FakeRestoreMessages;
import me.qiooip.lazarus.modules.restore.support.FakeRestorePlayers;
import me.qiooip.lazarus.modules.restore.support.TestConsoleSender;
import me.qiooip.lazarus.modules.restore.support.TestRestorePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InventoryRestoreCommandTest {

    private RestoreApi api;
    private FakeRestoreMessages messages;
    private FakeRestorePlayers players;
    private InventoryRestoreCommand command;
    private Player player;
    private List<String> playerMessages;
    private Set<String> permissions;

    @BeforeEach
    void setUp() {
        this.api = mock(RestoreApi.class);
        this.messages = new FakeRestoreMessages();
        this.players = new FakeRestorePlayers();
        this.command = new InventoryRestoreCommand(this.api, this.messages, this.players);
        this.player = mock(Player.class);
        this.playerMessages = new ArrayList<>();
        this.permissions = new HashSet<>();
        when(this.player.getName()).thenReturn("Admin");
        when(this.player.hasPermission(anyString()))
            .thenAnswer(invocation -> this.permissions.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            this.playerMessages.add(invocation.getArgument(0));
            return null;
        }).when(this.player).sendMessage(anyString());
    }

    private void allow(String permission) {
        this.permissions.add(permission);
    }

    @Test
    void consoleSenderIsRejectedBeforePermissionAndUsageChecks() {
        TestConsoleSender console = new TestConsoleSender();

        this.command.execute(console, "inventoryrestore", new String[0]);

        assertEquals(Collections.singletonList("PFOR_PLAYERS_ONLY"), console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.players.requested.isEmpty());

        console.clearMessages();
        this.messages.prefix = "LIVE";
        this.command.execute(console, "invrestore", new String[]{"Target"});

        assertEquals(Collections.singletonList("LIVEFOR_PLAYERS_ONLY"), console.getMessages());
        verifyNoInteractions(this.api);
        assertTrue(this.players.requested.isEmpty());
    }

    @Test
    void playerWithoutPermissionIsRejectedBeforeUsageAndTargetLookup() {
        this.command.execute(this.player, "inventoryrestore", new String[0]);

        assertEquals(Collections.singletonList("PNO_PERMISSION"), this.playerMessages);
        verifyNoInteractions(this.api);
        assertTrue(this.players.requested.isEmpty());

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.messages.put(RestoreMessage.COMMANDS_NO_PERMISSION, "DENIED");
        this.command.execute(this.player, "inventoryrestore", new String[]{"Target"});

        assertEquals(Collections.singletonList("LIVEDENIED"), this.playerMessages);
        verifyNoInteractions(this.api);
        assertTrue(this.players.requested.isEmpty());
    }

    @Test
    void authorizedPlayerGetsUsageWhenNoArguments() {
        this.allow("lazarus.invrestore");

        this.command.execute(this.player, "inventoryrestore", new String[0]);

        assertEquals(Collections.singletonList("PUSAGE"), this.playerMessages);
        verifyNoInteractions(this.api);
        assertTrue(this.players.requested.isEmpty());

        this.playerMessages.clear();
        this.messages.prefix = "LIVE";
        this.messages.put(RestoreMessage.INVENTORY_RESTORE_USAGE, "LIVE_USAGE");
        this.command.execute(this.player, "invrestore", new String[0]);

        assertEquals(Collections.singletonList("LIVELIVE_USAGE"), this.playerMessages);
    }

    @Test
    void authorizedPlayerGetsOfflineMessageWhenTargetMissing() {
        this.allow("lazarus.invrestore");
        this.messages.prefix = "LIVE";
        this.messages.put(RestoreMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");

        this.command.execute(this.player, "lastinv", new String[]{"Ghost"});

        assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.playerMessages);
        assertEquals(Collections.singletonList("Ghost"), this.players.requested);
        verifyNoInteractions(this.api);
    }

    @Test
    void authorizedPlayerOpensPreviewForOnlineTargetIgnoringExtraArguments() {
        this.allow("lazarus.invrestore");
        TestRestorePlayer target = new TestRestorePlayer("Target");
        this.players.online.put("Target", target.asPlayer());
        this.messages.prefix = "LIVE";

        boolean handled = this.command.execute(this.player, "invrollback", new String[]{"Target", "extra"});

        assertTrue(handled);
        assertEquals(Collections.singletonList("Target"), this.players.requested);
        verify(this.api).openRestoreInventory(this.player, target.asPlayer());
        assertEquals(Collections.emptyList(), this.playerMessages);
    }

    @Test
    void tabCompleteAlwaysReturnsNull() {
        CommandSender sender = mock(CommandSender.class);

        assertNull(this.command.tabComplete(sender, "inventoryrestore", new String[0]));
        assertNull(this.command.tabComplete(sender, "inventoryrestore", new String[]{"T"}));
    }
}
