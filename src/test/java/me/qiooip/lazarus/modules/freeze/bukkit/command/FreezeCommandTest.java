package me.qiooip.lazarus.modules.freeze.bukkit.command;

import me.qiooip.lazarus.modules.freeze.api.FreezeApi;
import me.qiooip.lazarus.modules.freeze.api.FreezeMessage;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeMessages;
import me.qiooip.lazarus.modules.freeze.support.FakeFreezeServer;
import me.qiooip.lazarus.modules.freeze.support.TestConsoleSender;
import me.qiooip.lazarus.modules.freeze.support.TestFreezePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class FreezeCommandTest {

    private FreezeApi api;
    private FakeFreezeMessages messages;
    private FakeFreezeServer server;
    private FreezeCommandHandler freeze;
    private FreezeAllCommandHandler freezeAll;
    private TestConsoleSender sender;
    private TestFreezePlayer target;

    @BeforeEach
    void setUp() {
        this.api = mock(FreezeApi.class);
        this.messages = new FakeFreezeMessages();
        this.server = new FakeFreezeServer();
        this.freeze = new FreezeCommandHandler(this.api, this.messages, this.server);
        this.freezeAll = new FreezeAllCommandHandler(this.api, this.messages);
        this.sender = new TestConsoleSender("lazarus.freeze", "lazarus.freezeall");
        this.server.consoleSender = this.sender;
        this.target = new TestFreezePlayer("Target");
        this.server.playersByName.put("Target", this.target.asPlayer());
    }

    @Test
    void permissionDenialsUseLiveMessages() {
        TestConsoleSender denied = new TestConsoleSender();
        this.messages.prefix = "LIVE";
        this.messages.put(FreezeMessage.COMMANDS_NO_PERMISSION, "DENIED");

        TestConsoleSender deniedFreeze = new TestConsoleSender();
        TestConsoleSender deniedFreezeAll = new TestConsoleSender();

        this.freeze.execute(deniedFreeze, "freeze", new String[]{"Target"});
        this.freezeAll.execute(deniedFreezeAll, "freezeall", new String[0]);

        assertEquals(Collections.singletonList("LIVEDENIED"), deniedFreeze.getMessages());
        assertEquals(Collections.singletonList("LIVEDENIED"), deniedFreezeAll.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void freezeValidatesUsageOfflineAndBypassThenDelegates() {
        this.messages.prefix = "LIVE";

        this.freeze.execute(this.sender, "freeze", new String[0]);
        assertEquals(Collections.singletonList("LIVEUSAGE"), this.sender.getMessages());

        this.sender.clearMessages();
        this.freeze.execute(this.sender, "ss", new String[]{"Ghost"});
        assertEquals(Collections.singletonList("LIVEOFFLINE Ghost"), this.sender.getMessages());

        this.target.permission("lazarus.freeze.bypass").permission("lazarus.freeze");
        this.sender.clearMessages();
        this.freeze.execute(this.sender, "freeze", new String[]{"Target", "ignored"});
        assertEquals(Collections.singletonList("LIVECANNOT Target"), this.sender.getMessages());
        verifyNoInteractions(this.api);

        this.sender.clearMessages();
        this.freeze.execute(this.target.asPlayer(), "freeze", new String[]{"Target"});
        verify(this.api).toggleFreeze(this.target.asPlayer(), this.target.asPlayer());

        TestFreezePlayer other = new TestFreezePlayer("Other");
        this.server.playersByName.put("Other", other.asPlayer());
        this.freeze.execute(this.sender, "freeze", new String[]{"Other"});
        verify(this.api).toggleFreeze(this.sender, other.asPlayer());
    }

    @Test
    void freezeAllDelegatesWhenPermittedAndAllowsConsole() {
        this.freezeAll.execute(this.sender, "freezeall", new String[]{"ignored"});
        verify(this.api).toggleFreezeAll(this.sender);

        TestConsoleSender console = new TestConsoleSender("lazarus.freezeall");
        this.freezeAll.execute(console, "ssall", new String[0]);
        verify(this.api).toggleFreezeAll(console);
    }

    @Test
    void tabCompletionFallsBackToBukkitDefault() {
        TestConsoleSender denied = new TestConsoleSender();
        assertNull(this.freeze.tabComplete(denied, "freeze", new String[]{""}));
        assertNull(this.freezeAll.tabComplete(denied, "freezeall", new String[]{""}));
        assertNull(this.freeze.tabComplete(this.sender, "freeze", new String[0]));
        assertNull(this.freezeAll.tabComplete(this.sender, "freezeall", new String[0]));
        assertNull(this.freeze.tabComplete(this.sender, "freeze", new String[]{"T"}));
        assertNull(this.freezeAll.tabComplete(this.sender, "freezeall", new String[]{"T"}));
    }

}
