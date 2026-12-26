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

class CoordsCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private CoordsCommandHandler handler;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.handler = new CoordsCommandHandler(this.messages, this.scheduler);
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestPlayer player = new TestPlayer("Player");
        assertTrue(this.handler.execute(player.asPlayer(), "coords", new String[] {"extra"}));
        assertEquals(Collections.singletonList("PNO_PERM"), player.messages());
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void permissionAllowsPlayerConsoleAndIgnoresArguments() {
        TestPlayer player = new TestPlayer("Player").permission("lazarus.coords");
        assertTrue(this.handler.execute(player.asPlayer(), "coords", new String[] {"ignored"}));
        assertEquals(Arrays.asList("C1", "C2"), player.messages());

        TestConsoleSender console = new TestConsoleSender().permission("lazarus.coords");
        assertTrue(this.handler.execute(console.asSender(), "coords", new String[0]));
        assertEquals(Arrays.asList("C1", "C2"), console.messages());
        assertTrue(this.scheduler.tasks.isEmpty());
    }

    @Test
    void consoleWithoutPermissionIsDenied() {
        TestConsoleSender console = new TestConsoleSender();
        assertTrue(this.handler.execute(console.asSender(), "coords", new String[0]));
        assertEquals(Collections.singletonList("PNO_PERM"), console.messages());
    }

    @Test
    void emptyMessageListSendsNothing() {
        this.messages.coordsMessage = Collections.emptyList();
        TestPlayer player = new TestPlayer("Player").permission("lazarus.coords");
        assertTrue(this.handler.execute(player.asPlayer(), "coords", new String[0]));
        assertTrue(player.messages().isEmpty());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        TestPlayer player = new TestPlayer("Player");
        assertNull(this.handler.tabComplete(player.asPlayer(), "coords", new String[0]));
    }
}
