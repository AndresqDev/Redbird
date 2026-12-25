package me.qiooip.lazarus.modules.crowbar.bukkit.command;

import me.qiooip.lazarus.modules.crowbar.api.CrowbarApi;
import me.qiooip.lazarus.modules.crowbar.api.CrowbarMessage;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarMessages;
import me.qiooip.lazarus.modules.crowbar.support.FakeCrowbarServer;
import me.qiooip.lazarus.modules.crowbar.support.TestConsoleSender;
import me.qiooip.lazarus.modules.crowbar.support.TestCrowbarPlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CrowbarCommandTest {

    private CrowbarApi api;
    private FakeCrowbarMessages messages;
    private FakeCrowbarServer server;
    private CrowbarCommandHandler handler;
    private TestCrowbarPlayer sender;
    private TestCrowbarPlayer target;
    private ItemStack crowbar;

    @BeforeEach
    void setUp() {
        this.api = mock(CrowbarApi.class);
        this.messages = new FakeCrowbarMessages();
        this.server = new FakeCrowbarServer();
        this.handler = new CrowbarCommandHandler(this.api, this.messages, this.server);
        this.sender = new TestCrowbarPlayer("Sender").permission("lazarus.crowbar");
        this.target = new TestCrowbarPlayer("Target");
        this.server.players.put("Target", this.target.asPlayer());
        this.crowbar = mock(ItemStack.class);
        when(this.api.getNewCrowbar()).thenReturn(this.crowbar);
    }

    @Test
    void missingPermissionDeniedBeforeUsageLookupOrApi() {
        TestCrowbarPlayer denied = new TestCrowbarPlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "crowbar", new String[]{"give", "Target"}));
        assertEquals(Collections.singletonList("P" + CrowbarMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.api);
        assertEquals(1, this.server.players.size());
    }

    @Test
    void consoleWithoutPermissionDeniedBeforeUsage() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console, "crowbar", new String[0]));
        assertEquals(Collections.singletonList("P" + CrowbarMessage.COMMANDS_NO_PERMISSION),
            console.getMessages());
    }

    @Test
    void usageWhenArgumentsMissingOrWrongSubcommand() {
        assertTrue(this.handler.execute(this.sender.asPlayer(), "crowbar", new String[0]));
        assertTrue(this.handler.execute(this.sender.asPlayer(), "crowbar", new String[]{"give"}));
        assertTrue(this.handler.execute(this.sender.asPlayer(), "crowbar", new String[]{"other", "Target"}));
        assertEquals(Collections.singletonList("P" + CrowbarMessage.CROWBAR_COMMAND_USAGE),
            this.sender.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void targetNotFoundUsesRawArgumentName() {
        assertTrue(this.handler.execute(this.sender.asPlayer(), "crowbar",
            new String[]{"give", "Ghost"}));
        assertEquals(Collections.singletonList("P" + CrowbarMessage.COMMANDS_PLAYER_NOT_ONLINE),
            this.sender.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void giveAddsCrowbarUpdatesTargetInventoryAndMessagesBoth() {
        assertTrue(this.handler.execute(this.sender.asPlayer(), "crowbar",
            new String[]{"GIVE", "Target", "extra"}));
        verify(this.target.inventory()).addItem(this.crowbar);
        verify(this.target.asPlayer()).updateInventory();
        assertEquals(Collections.singletonList("P" + CrowbarMessage.CROWBAR_GAVE),
            this.sender.messages());
        assertEquals(Collections.singletonList("P" + CrowbarMessage.CROWBAR_RECEIVED),
            this.target.messages());
    }

    @Test
    void nonPlayerSenderWithArgumentsCastsToPlayerAfterTargetCheck() {
        CommandSender remote = mock(CommandSender.class);
        List<String> remoteMessages = new ArrayList<>();
        when(remote.hasPermission("lazarus.crowbar")).thenReturn(true);
        doAnswer(invocation -> {
            remoteMessages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());
        this.server.players.put("Missing", null);

        assertTrue(this.handler.execute(remote, "crowbar", new String[]{"give", "Missing"}));
        assertEquals(Collections.singletonList("P" + CrowbarMessage.COMMANDS_PLAYER_NOT_ONLINE),
            remoteMessages);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "crowbar", new String[]{"give", "Target"}));
    }

    @Test
    void tabCompletionReturnsNullToUseDefaultBukkitCompletion() {
        assertNull(this.handler.tabComplete(this.sender.asPlayer(), "crowbar", new String[0]));
        assertNull(this.handler.tabComplete(this.sender.asPlayer(), "crowbar",
            new String[]{"give", "T"}));
        assertNull(this.handler.tabComplete(new TestConsoleSender(), "crowbar", new String[]{" "}));
    }
}
