package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsClock;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsPlugin;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LazarusCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsPlugin plugin;
    private FakeTopCommandsClock clock;
    private LazarusCommandHandler handler;
    private TestPlayer player;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.plugin = new FakeTopCommandsPlugin();
        this.clock = new FakeTopCommandsClock();
        this.handler = new LazarusCommandHandler(this.messages, this.scheduler, this.plugin,
            this.clock);
        this.player = new TestPlayer("Player");
    }

    private void assertPluginInfo(TestPlayer sender) {
        assertEquals(Arrays.asList(
            "C(&4&m---&8&m------------------------------------&4&m---)",
            "C( &7Lazarus core made by: &cqIooIp)",
            "C( &7Plugin version: &c1.4.6)",
            "C(&4&m---&8&m------------------------------------&4&m---)"
        ), sender.messages());
    }

    @Test
    void invalidArgumentsSendPluginInfoWithoutPermissionCheckOrReload() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "lazarus", new String[0]));
        this.assertPluginInfo(this.player);
        this.player.clearMessages();

        assertTrue(this.handler.execute(this.player.asPlayer(), "lazarus",
            new String[] {"nope"}));
        this.assertPluginInfo(this.player);
        this.player.clearMessages();

        assertTrue(this.handler.execute(this.player.asPlayer(), "lazarus",
            new String[] {"reload", "extra"}));
        this.assertPluginInfo(this.player);
        assertEquals(3, this.plugin.versionCalls);
        assertEquals(0, this.plugin.reloadCalls);
        assertEquals(0, this.clock.calls);
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void reloadWithoutPermissionSendsPluginInfoCaseInsensitively() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "lazarus",
            new String[] {"RELOAD"}));
        this.assertPluginInfo(this.player);
        assertEquals(1, this.plugin.versionCalls);
        assertEquals(0, this.plugin.reloadCalls);
        assertEquals(0, this.clock.calls);
    }

    @Test
    void reloadWithPermissionReloadsAndReportsElapsedMilliseconds() {
        this.player.permission("lazarus.reload");
        this.clock.now = 100;
        this.plugin.onReload = () -> this.clock.now = 145;

        assertTrue(this.handler.execute(this.player.asPlayer(), "lazarus",
            new String[] {"reload"}));

        assertEquals(1, this.plugin.reloadCalls);
        assertEquals(2, this.clock.calls);
        assertEquals(0, this.plugin.versionCalls);
        assertTrue(this.plugin.coloredInputs.isEmpty());
        assertEquals(Collections.singletonList("PRELOADED:45"), this.player.messages());
    }

    @Test
    void reloadSupportsUppercaseAndConsole() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.reload");
        this.clock.now = 5;
        this.plugin.onReload = () -> this.clock.now = 9;

        assertTrue(this.handler.execute(console.asSender(), "lazarus",
            new String[] {"ReLoAd"}));

        assertEquals(1, this.plugin.reloadCalls);
        assertEquals(Collections.singletonList("PRELOADED:4"), console.messages());
    }

    @Test
    void reloadFailurePropagatesWithoutMessage() {
        this.player.permission("lazarus.reload");
        this.clock.now = 10;
        this.plugin.onReload = () -> {
            throw new IllegalStateException("boom");
        };

        IllegalStateException error = assertThrows(IllegalStateException.class,
            () -> this.handler.execute(this.player.asPlayer(), "lazarus",
                new String[] {"reload"}));
        assertEquals("boom", error.getMessage());
        assertEquals(1, this.plugin.reloadCalls);
        assertEquals(1, this.clock.calls);
        assertTrue(this.player.messages().isEmpty());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(this.player.asPlayer(), "lazarus", new String[0]));
    }
}
