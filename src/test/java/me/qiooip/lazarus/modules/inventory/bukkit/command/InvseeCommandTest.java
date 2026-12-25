package me.qiooip.lazarus.modules.inventory.bukkit.command;

import me.qiooip.lazarus.modules.inventory.api.InventoryApi;
import me.qiooip.lazarus.modules.inventory.api.InventoryMessage;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryMessages;
import me.qiooip.lazarus.modules.inventory.support.FakeInventoryServer;
import me.qiooip.lazarus.modules.inventory.support.TestConsoleSender;
import me.qiooip.lazarus.modules.inventory.support.TestInventoryPlayer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class InvseeCommandTest {

    private InventoryApi api;
    private FakeInventoryMessages messages;
    private FakeInventoryServer server;
    private InvseeCommandHandler handler;
    private TestInventoryPlayer viewer;
    private TestInventoryPlayer target;

    @BeforeEach
    void setUp() {
        this.api = mock(InventoryApi.class);
        this.messages = new FakeInventoryMessages();
        this.server = new FakeInventoryServer();
        this.handler = new InvseeCommandHandler(this.api, this.messages, this.server);
        this.viewer = new TestInventoryPlayer("Viewer").permission("lazarus.invsee");
        this.target = new TestInventoryPlayer("Target");
        this.server.playersByName.put("Target", this.target.asPlayer());
    }

    @Test
    void consoleRejectedBeforePermission() {
        TestConsoleSender console = new TestConsoleSender();

        this.handler.execute(console, "invsee", new String[]{"Target"});

        assertEquals(Collections.singletonList("P" + InventoryMessage.COMMANDS_FOR_PLAYERS_ONLY),
            console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void permissionDeniedBeforeUsage() {
        TestInventoryPlayer denied = new TestInventoryPlayer("Denied");
        this.handler.execute(denied.asPlayer(), "invsee", new String[0]);
        assertEquals(Collections.singletonList("P" + InventoryMessage.COMMANDS_NO_PERMISSION),
            denied.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonConsoleNonPlayerValidatesBeforeCastLikeLegacy() {
        CommandSender remote = mock(CommandSender.class);
        List<String> messages = new ArrayList<>();
        when(remote.hasPermission("lazarus.invsee")).thenReturn(true);
        doAnswer(invocation -> {
            messages.add(invocation.getArgument(0));
            return null;
        }).when(remote).sendMessage(anyString());

        this.handler.execute(remote, "invsee", new String[0]);
        assertEquals(Collections.singletonList("P" + InventoryMessage.INVSEE_USAGE), messages);
        messages.clear();

        this.handler.execute(remote, "invsee", new String[]{"Ghost"});
        assertEquals(Collections.singletonList("POFFLINE Ghost"), messages);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "invsee", new String[]{"Target"}));
        verifyNoInteractions(this.api);
    }

    @Test
    void validatesUsageOfflineAndDelegatesIgnoringExtraArgs() {
        this.handler.execute(this.viewer.asPlayer(), "invsee", new String[0]);
        assertEquals(Collections.singletonList("P" + InventoryMessage.INVSEE_USAGE), this.viewer.messages());
        this.viewer.clearMessages();

        this.handler.execute(this.viewer.asPlayer(), "invsee", new String[]{"Ghost"});
        assertEquals(Collections.singletonList("POFFLINE Ghost"), this.viewer.messages());
        this.viewer.clearMessages();

        this.handler.execute(this.viewer.asPlayer(), "invsee", new String[]{"Target", "extra"});
        verify(this.api).openInvseeInventory(this.viewer.asPlayer(), this.target.asPlayer());
        assertTrue(this.viewer.messages().isEmpty());
    }

    @Test
    void tabCompletionRequiresPermissionAndHandlesNoArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.handler.tabComplete(denied, "invsee", new String[]{""}).isEmpty());
        TestConsoleSender allowed = new TestConsoleSender("lazarus.invsee");
        assertTrue(this.handler.tabComplete(allowed, "invsee", new String[0]).isEmpty());
        assertTrue(allowed.getMessages().isEmpty());
    }

    @Test
    void offlineMessageUsesArgumentNotResolvedName() {
        TestInventoryPlayer granted = new TestInventoryPlayer("Granted").permission("lazarus.invsee");
        this.messages.put(InventoryMessage.COMMANDS_PLAYER_NOT_ONLINE, "OFFLINE <player>");
        this.handler.execute(granted.asPlayer(), "invsee", new String[]{"tArGet" + "X"});
        assertEquals(Collections.singletonList("POFFLINE tArGetX"), granted.messages());
    }
}
