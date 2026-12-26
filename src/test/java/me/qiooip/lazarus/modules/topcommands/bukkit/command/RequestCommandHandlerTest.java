package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.TestConsoleSender;
import me.qiooip.lazarus.modules.topcommands.support.TestPlayer;
import me.qiooip.lazarus.modules.topcommands.support.TestSender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsCooldowns cooldowns;
    private FakeTopCommandsConfig config;
    private FakeTopCommandsFormatter formatter;
    private FakeTopCommandsBroadcasts broadcasts;
    private RequestCommandHandler handler;
    private TestPlayer player;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.cooldowns = new FakeTopCommandsCooldowns();
        this.config = new FakeTopCommandsConfig();
        this.config.requestCooldown = 41;
        this.formatter = new FakeTopCommandsFormatter();
        this.broadcasts = new FakeTopCommandsBroadcasts();
        this.handler = new RequestCommandHandler(this.messages, this.scheduler, this.cooldowns,
            this.config, this.formatter, this.broadcasts);
        this.player = new TestPlayer("Player").permission("lazarus.request");
    }

    @Test
    void consoleIsRejectedBeforePermissionAndUsage() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.request");
        assertTrue(this.handler.execute(console.asSender(), "request", new String[0]));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());
        assertEquals(0, this.cooldowns.cooldownCalls);
    }

    @Test
    void permissionDeniedAndRemoteCastAfterEmptyGuard() {
        TestPlayer denied = new TestPlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "request", new String[] {"hello"}));
        assertEquals(Collections.singletonList("PNO_PERM"), denied.messages());

        TestSender remote = new TestSender().permission("lazarus.request");
        assertTrue(this.handler.execute(remote.asSender(), "request", new String[0]));
        assertEquals(Collections.singletonList("PREQUEST_USAGE"), remote.messages());
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote.asSender(), "request", new String[] {"hello"}));
    }

    @Test
    void emptyArgumentsSendUsageBeforeCooldownLookup() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "request", new String[0]));
        assertEquals(Collections.singletonList("PREQUEST_USAGE"), this.player.messages());
        assertEquals(0, this.cooldowns.cooldownCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void activeCooldownSendsSecondsWithoutBroadcastOrActivation() {
        this.cooldowns.active = true;
        this.cooldowns.timeLeft = "9.99";

        assertTrue(this.handler.execute(this.player.asPlayer(), "request",
            new String[] {"hello"}));

        assertEquals(Collections.singletonList("PREQUEST_CD:9.99"), this.player.messages());
        assertEquals(1, this.cooldowns.cooldownCalls);
        assertEquals(Collections.singletonList("REQUEST"), this.cooldowns.isActiveNames);
        assertEquals(Collections.singletonList("REQUEST"), this.cooldowns.timeLeftNames);
        assertTrue(this.cooldowns.activations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(0, this.formatter.joinCalls.size());
    }

    @Test
    void successfulRequestBroadcastsThenConfirmsAndActivatesCooldown() {
        this.messages.requestFormat = Arrays.asList(
            "L1 <player>: <message>",
            "L2 <message>");

        assertTrue(this.handler.execute(this.player.asPlayer(), "request",
            new String[] {"hello", "world"}));

        assertEquals(1, this.formatter.joinCalls.size());
        assertEquals(" ", this.formatter.joinCalls.get(0).delimiter);
        assertEquals(1, this.formatter.joinCalls.get(0).start);
        assertEquals(Arrays.asList("hello", "world"),
            Arrays.asList(this.formatter.joinCalls.get(0).array));

        assertEquals(2, this.broadcasts.messages.size());
        assertEquals("L1 Player: hello world", this.broadcasts.messages.get(0).message);
        assertEquals("lazarus.request.receive", this.broadcasts.messages.get(0).permission);
        assertEquals("L2 hello world", this.broadcasts.messages.get(1).message);
        assertEquals("lazarus.request.receive", this.broadcasts.messages.get(1).permission);

        assertEquals(Collections.singletonList("PREQUESTED"), this.player.messages());
        assertEquals(1, this.cooldowns.activations.size());
        FakeTopCommandsCooldowns.Activation activation = this.cooldowns.activations.get(0);
        assertEquals(this.player.asPlayer(), activation.player);
        assertEquals("REQUEST", activation.name);
        assertEquals(41, activation.delay);
        assertEquals("PREQUEST_EXPIRED", activation.message);
        assertEquals(0, this.cooldowns.timeLeftCalls);
    }

    @Test
    void emptyRequestFormatSkipsBroadcastsStillConfirmsAndActivates() {
        this.messages.requestFormat = Collections.emptyList();
        this.config.requestCooldown = 0;

        assertTrue(this.handler.execute(this.player.asPlayer(), "request",
            new String[] {"hello"}));

        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(Collections.singletonList("PREQUESTED"), this.player.messages());
        assertEquals(1, this.cooldowns.activations.size());
        assertEquals(0, this.cooldowns.activations.get(0).delay);
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(this.player.asPlayer(), "request", new String[0]));
    }

    @Test
    void unusedScheduler() {
        assertTrue(this.scheduler.tasks.isEmpty());
    }
}
