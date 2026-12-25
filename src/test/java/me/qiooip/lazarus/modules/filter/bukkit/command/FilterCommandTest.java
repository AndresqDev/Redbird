package me.qiooip.lazarus.modules.filter.bukkit.command;

import me.qiooip.lazarus.modules.filter.api.FilterApi;
import me.qiooip.lazarus.modules.filter.api.FilterMessage;
import me.qiooip.lazarus.modules.filter.support.FakeFilterMessages;
import me.qiooip.lazarus.modules.filter.support.TestConsoleSender;
import me.qiooip.lazarus.modules.filter.support.TestFilterPlayer;
import org.bukkit.command.CommandSender;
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

class FilterCommandTest {

    private FilterApi api;
    private FakeFilterMessages messages;
    private FilterCommandHandler handler;
    private TestFilterPlayer player;

    @BeforeEach
    void setUp() {
        this.api = mock(FilterApi.class);
        this.messages = new FakeFilterMessages();
        this.handler = new FilterCommandHandler(this.api, this.messages);
        this.player = new TestFilterPlayer("Player");
    }

    @Test
    void consoleRejectedBeforePermission() {
        this.messages.put(FilterMessage.COMMANDS_FOR_PLAYERS_ONLY, "ONLY");
        TestConsoleSender console = new TestConsoleSender();

        this.handler.execute(console, "filter", new String[]{"list"});

        assertEquals(Collections.singletonList("PONLY"), console.getMessages());
        verifyNoInteractions(this.api);
    }

    @Test
    void permissionDeniedChecksBeforeUsage() {
        this.messages.put(FilterMessage.COMMANDS_NO_PERMISSION, "DENIED");

        this.handler.execute(this.player.asPlayer(), "filter", new String[0]);

        assertEquals(Collections.singletonList("PDENIED"), this.player.messages());
        verifyNoInteractions(this.api);
    }

    @Test
    void nonConsoleNonPlayerCastsLikeLegacyBaseCommand() {
        CommandSender remote = mock(CommandSender.class);
        when(remote.hasPermission("lazarus.filter")).thenReturn(true);

        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote, "filter", new String[]{"list"}));
        verifyNoInteractions(this.api);
    }

    @Test
    void usageShapesPrintRawLines() {
        TestFilterPlayer granted = new TestFilterPlayer("Granted").permission("lazarus.filter");
        String[][] invalid = {new String[0], new String[]{"bogus"}, new String[]{"add"},
            new String[]{"remove"}, new String[]{"list", "extra"}, new String[]{"toggle", "x"},
            new String[]{"clear", "x"}, new String[]{"bogus", "arg"}};
        for(String[] args : invalid) {
            granted.clearMessages();
            this.handler.execute(granted.asPlayer(), "filter", args);
            assertEquals(Arrays.asList("U1", "U2"), granted.messages());
        }
        verifyNoInteractions(this.api);
    }

    @Test
    void singleArgumentSubcommandsDelegateIgnoringCase() {
        TestFilterPlayer granted = new TestFilterPlayer("Granted").permission("lazarus.filter");

        this.handler.execute(granted.asPlayer(), "filter", new String[]{"LIST"});
        verify(this.api).listFilter(granted.asPlayer());
        this.handler.execute(granted.asPlayer(), "filter", new String[]{"toggle"});
        verify(this.api).toggleFilter(granted.asPlayer());
        this.handler.execute(granted.asPlayer(), "filter", new String[]{"CLEAR"});
        verify(this.api).clearFilter(granted.asPlayer());
    }

    @Test
    void addAndRemoveUseOnlySecondArgument() {
        TestFilterPlayer granted = new TestFilterPlayer("Granted").permission("lazarus.filter");

        this.handler.execute(granted.asPlayer(), "filter", new String[]{"ADD", "IRON_ORE", "extra"});
        verify(this.api).addItem(granted.asPlayer(), "IRON_ORE");
        this.handler.execute(granted.asPlayer(), "filter", new String[]{"REMOVE", "DIAMOND", "extra"});
        verify(this.api).removeItem(granted.asPlayer(), "DIAMOND");
    }

    @Test
    void tabCompletionRequiresPermissionAndHandlesNoArguments() {
        TestConsoleSender denied = new TestConsoleSender();
        assertTrue(this.handler.tabComplete(denied, "filter", new String[]{""}).isEmpty());
        TestConsoleSender allowed = new TestConsoleSender("lazarus.filter");
        assertTrue(this.handler.tabComplete(allowed, "filter", new String[0]).isEmpty());
        assertTrue(allowed.getMessages().isEmpty());
    }
}
