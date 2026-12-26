package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private HelpCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.handler = new HelpCommandHandler(this.messages, this.scheduler);
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "help", new String[0]));
        assertEquals(Collections.singletonList("PNO_PERM"), player.messages());
    }

    @Test
    void permissionAllowsPlayerAndConsoleIgnoringArguments() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.help");
        assertTrue(this.handler.execute(player.asPlayer(), "?", new String[] {"extra"}));
        assertEquals(Arrays.asList("H1", "H2"), player.messages());

        TestConsoleSender console = new TestConsoleSender().permission("lazarus.help");
        assertTrue(this.handler.execute(console.asSender(), "help", new String[0]));
        assertEquals(Arrays.asList("H1", "H2"), console.messages());
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void emptyHelpListSendsNothing() {
        this.messages.helpMessage = Collections.emptyList();
        TestPlayer player = new TestPlayer("Player").permission("lazarus.help");
        assertTrue(this.handler.execute(player.asPlayer(), "help", new String[0]));
        assertTrue(player.messages().isEmpty());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(new TestConsoleSender().asSender(), "help",
            new String[0]));
    }
}
