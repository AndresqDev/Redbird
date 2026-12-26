package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsBroadcasts;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsConfig;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsCooldowns;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsScheduler;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsServer;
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

class ReportCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsServer server;
    private FakeTopCommandsCooldowns cooldowns;
    private FakeTopCommandsConfig config;
    private FakeTopCommandsFormatter formatter;
    private FakeTopCommandsBroadcasts broadcasts;
    private ReportCommandHandler handler;
    private TestPlayer player;
    private TestPlayer target;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.server = new FakeTopCommandsServer();
        this.cooldowns = new FakeTopCommandsCooldowns();
        this.config = new FakeTopCommandsConfig();
        this.config.reportCooldown = 37;
        this.formatter = new FakeTopCommandsFormatter();
        this.broadcasts = new FakeTopCommandsBroadcasts();
        this.handler = new ReportCommandHandler(this.messages, this.scheduler, this.server,
            this.cooldowns, this.config, this.formatter, this.broadcasts);
        this.player = new TestPlayer("Player").permission("lazarus.report");
        this.target = new TestPlayer("Target");
        this.server.players.put("Target", this.target.asPlayer());
    }

    @Test
    void consoleIsRejectedBeforePermissionAndUsage() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.report");
        assertTrue(this.handler.execute(console.asSender(), "report", new String[0]));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());
        assertEquals(0, this.cooldowns.cooldownCalls);
    }

    @Test
    void permissionDeniedAndRemoteCastAfterLengthGuard() {
        TestPlayer denied = new TestPlayer("Denied");
        assertTrue(this.handler.execute(denied.asPlayer(), "report", new String[0]));
        assertEquals(Collections.singletonList("PNO_PERM"), denied.messages());

        TestSender remote = new TestSender().permission("lazarus.report");
        assertTrue(this.handler.execute(remote.asSender(), "report", new String[] {"one"}));
        assertEquals(Collections.singletonList("PREPORT_USAGE"), remote.messages());
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote.asSender(), "report", new String[] {"Target", "r"}));
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void lengthBelowTwoSendsUsageBeforePlayerCast() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "report", new String[0]));
        assertEquals(Collections.singletonList("PREPORT_USAGE"), this.player.messages());
        this.player.clearMessages();
        assertTrue(this.handler.execute(this.player.asPlayer(), "report", new String[] {"Target"}));
        assertEquals(Collections.singletonList("PREPORT_USAGE"), this.player.messages());
        assertEquals(0, this.cooldowns.cooldownCalls);
    }

    @Test
    void missingTargetSendsNotOnlineBeforeCooldownLookup() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "report",
            new String[] {"Ghost", "reason"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), this.player.messages());
        assertEquals(0, this.cooldowns.cooldownCalls);
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void activeCooldownSendsSecondsWithoutBroadcastOrActivation() {
        this.cooldowns.active = true;
        this.cooldowns.timeLeft = "7.25";

        assertTrue(this.handler.execute(this.player.asPlayer(), "report",
            new String[] {"Target", "reason"}));

        assertEquals(Collections.singletonList("PREPORT_CD:7.25"), this.player.messages());
        assertEquals(1, this.cooldowns.cooldownCalls);
        assertEquals(Collections.singletonList("REPORT"), this.cooldowns.isActiveNames);
        assertEquals(Collections.singletonList("REPORT"), this.cooldowns.timeLeftNames);
        assertTrue(this.cooldowns.activations.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(0, this.formatter.joinCalls.size());
    }

    @Test
    void successfulReportBroadcastsReasonThenConfirmsAndActivatesCooldown() {
        this.messages.reportFormat = Arrays.asList(
            "L1 <reporter> <suspect> <reason>",
            "L2 <reason>");

        assertTrue(this.handler.execute(this.player.asPlayer(), "report",
            new String[] {"Target", "spam", "with", "more"}));

        assertEquals(1, this.formatter.joinCalls.size());
        assertEquals(" ", this.formatter.joinCalls.get(0).delimiter);
        assertEquals(2, this.formatter.joinCalls.get(0).start);
        assertEquals(Arrays.asList("Target", "spam", "with", "more"),
            Arrays.asList(this.formatter.joinCalls.get(0).array));

        assertEquals(2, this.broadcasts.messages.size());
        assertEquals("L1 Player Target spam with more", this.broadcasts.messages.get(0).message);
        assertEquals("lazarus.report.receive", this.broadcasts.messages.get(0).permission);
        assertEquals("L2 spam with more", this.broadcasts.messages.get(1).message);
        assertEquals("lazarus.report.receive", this.broadcasts.messages.get(1).permission);

        assertEquals(Collections.singletonList("PREPORTED:Target"), this.player.messages());
        assertEquals(1, this.cooldowns.activations.size());
        FakeTopCommandsCooldowns.Activation activation = this.cooldowns.activations.get(0);
        assertEquals(this.player.asPlayer(), activation.player);
        assertEquals("REPORT", activation.name);
        assertEquals(37, activation.delay);
        assertEquals("PREPORT_EXPIRED", activation.message);
        assertEquals(0, this.cooldowns.timeLeftCalls);
    }

    @Test
    void emptyReportFormatSkipsBroadcastsStillConfirmsAndActivates() {
        this.messages.reportFormat = Collections.emptyList();
        this.config.reportCooldown = 0;

        assertTrue(this.handler.execute(this.player.asPlayer(), "report",
            new String[] {"Target", "reason"}));

        assertTrue(this.broadcasts.messages.isEmpty());
        assertEquals(Collections.singletonList("PREPORTED:Target"), this.player.messages());
        assertEquals(1, this.cooldowns.activations.size());
        assertEquals(0, this.cooldowns.activations.get(0).delay);
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(this.player.asPlayer(), "report", new String[0]));
    }

    @Test
    void unusedScheduler() {
        assertTrue(this.scheduler.tasks.isEmpty());
    }
}
