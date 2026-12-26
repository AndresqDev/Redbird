package me.qiooip.lazarus.modules.topcommands.bukkit.command;

import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsFormatter;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsMessages;
import me.qiooip.lazarus.modules.topcommands.support.FakeTopCommandsProfiles;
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

class SpawnCreditsCommandHandlerTest {

    private FakeTopCommandsMessages messages;
    private FakeTopCommandsScheduler scheduler;
    private FakeTopCommandsServer server;
    private FakeTopCommandsProfiles profiles;
    private FakeTopCommandsFormatter formatter;
    private SpawnCreditsCommandHandler handler;
    private TestPlayer player;
    private TestPlayer target;
    private TestPlayer admin;

    @BeforeEach
    void setUp() {
        this.messages = new FakeTopCommandsMessages();
        this.scheduler = new FakeTopCommandsScheduler();
        this.server = new FakeTopCommandsServer();
        this.profiles = new FakeTopCommandsProfiles();
        this.formatter = new FakeTopCommandsFormatter();
        this.handler = new SpawnCreditsCommandHandler(this.messages, this.scheduler, this.server,
            this.profiles, this.formatter);
        this.player = new TestPlayer("Player");
        this.target = new TestPlayer("Target");
        this.admin = new TestPlayer("Admin").permission("lazarus.spawncredits");
        this.server.players.put("Player", this.player.asPlayer());
        this.server.players.put("Target", this.target.asPlayer());
        this.server.players.put("Admin", this.admin.asPlayer());
        this.profiles.addProfile(this.target.asPlayer(), 10);
    }

    @Test
    void playerWithoutPermissionOnlyAllowsCheckForms() {
        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits", new String[0]));
        assertEquals(Collections.singletonList("SP_PLAYER"), this.player.messages());
        this.player.clearMessages();

        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits",
            new String[] {"add", "Target", "5"}));
        assertEquals(Collections.singletonList("SP_PLAYER"), this.player.messages());
        assertTrue(this.profiles.profiles.get(this.target.getUniqueId()).changeCalls == 0);
        this.player.clearMessages();

        this.profiles.addProfile(this.player.asPlayer(), 7);
        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits",
            new String[] {"CHECK"}));
        assertEquals(Collections.singletonList("PSP_SELF:7"), this.player.messages());
        this.player.clearMessages();

        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits",
            new String[] {"check", "Target"}));
        assertEquals(Collections.singletonList("PSP_OTHERS:Target:10"), this.player.messages());
        this.player.clearMessages();

        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits",
            new String[] {"check", "Ghost"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), this.player.messages());
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void checkSelfWithExplicitOwnNameStillUsesReferenceEquality() {
        this.profiles.addProfile(this.player.asPlayer(), 3);
        this.player.permission("lazarus.spawncredits");

        assertTrue(this.handler.execute(this.player.asPlayer(), "spawncredits",
            new String[] {"check", "Player"}));

        assertEquals(Collections.singletonList("PSP_SELF:3"), this.player.messages());
        assertEquals(Collections.singletonList("Player"), this.server.playerLookups);
    }

    @Test
    void consoleCheckWithoutTargetIsRejectedAndRemoteCasts() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.spawncredits");
        assertTrue(this.handler.execute(console.asSender(), "spawncredits",
            new String[] {"check"}));
        assertEquals(Collections.singletonList("PFOR_PLAYERS"), console.messages());

        TestSender remote = new TestSender().permission("lazarus.spawncredits");
        assertThrows(ClassCastException.class,
            () -> this.handler.execute(remote.asSender(), "spawncredits",
                new String[] {"check"}));
    }

    @Test
    void adminCheckSelfAndOthers() {
        this.profiles.addProfile(this.admin.asPlayer(), 4);

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"check"}));
        assertEquals(Collections.singletonList("PSP_SELF:4"), this.admin.messages());
        this.admin.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"check", "Target"}));
        assertEquals(Collections.singletonList("PSP_OTHERS:Target:10"), this.admin.messages());
        this.admin.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"check", "Ghost"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), this.admin.messages());
    }

    @Test
    void adminUsageValidationBranches() {
        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits", new String[0]));
        assertEquals(Arrays.asList("SP_ADMIN1", "SP_ADMIN2"), this.admin.messages());
        this.admin.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Target"}));
        assertEquals(Arrays.asList("SP_ADMIN1", "SP_ADMIN2"), this.admin.messages());
        this.admin.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Ghost", "5"}));
        assertEquals(Collections.singletonList("PNOT_ONLINE:Ghost"), this.admin.messages());
        this.admin.clearMessages();

        this.formatter.integerResult = false;
        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Target", "abc"}));
        assertEquals(Collections.singletonList("PBAD_NUMBER"), this.admin.messages());
        assertEquals(Collections.singletonList("abc"), this.formatter.integerChecks);
        assertEquals(0, this.profiles.calls);
        this.admin.clearMessages();

        this.formatter.integerResult = true;
        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"bogus", "Target", "5"}));
        assertEquals(Arrays.asList("SP_ADMIN1", "SP_ADMIN2"), this.admin.messages());
        assertEquals(0, this.profiles.calls);
        assertEquals(0, this.scheduler.calls);
    }

    @Test
    void addAndGiveApplyAbsoluteAmountAndMessageBothParties() {
        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"add", "Target", "5"}));

        FakeTopCommandsProfiles.FakeProfile profile = this.profiles
            .profileOf(this.target.asPlayer());
        assertEquals(15, profile.spawnCredits);
        assertEquals(1, profile.changeCalls);
        assertEquals(2, profile.spawnCreditsCalls);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Admin:15"),
            this.admin.messages());
        assertEquals(Collections.singletonList("PSP_AMOUNT:Admin:15"),
            this.target.messages());
        this.admin.clearMessages();
        this.target.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"GIVE", "Target", "-4"}));
        assertEquals(19, profile.spawnCredits);
        assertEquals(2, profile.changeCalls);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Admin:19"),
            this.admin.messages());
        assertEquals(Collections.singletonList("PSP_AMOUNT:Admin:19"),
            this.target.messages());
    }

    @Test
    void removeUsesAbsoluteDifferenceAndSetUsesAbsoluteValue() {
        FakeTopCommandsProfiles.FakeProfile profile = this.profiles
            .profileOf(this.target.asPlayer());
        profile.spawnCredits = 2;

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"remove", "Target", "10"}));
        assertEquals(8, profile.spawnCredits);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Admin:8"),
            this.admin.messages());
        this.admin.clearMessages();
        this.target.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Target", "-4"}));
        assertEquals(4, profile.spawnCredits);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Admin:4"),
            this.admin.messages());
        assertEquals(Collections.singletonList("PSP_AMOUNT:Admin:4"),
            this.target.messages());
        this.admin.clearMessages();
        this.target.clearMessages();

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Target", "-2147483648"}));
        assertEquals(Integer.MIN_VALUE, profile.spawnCredits);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Admin:-2147483648"),
            this.admin.messages());
    }

    @Test
    void targetSameAsSenderReceivesBothMessagesInOrder() {
        this.profiles.addProfile(this.admin.asPlayer(), 2);

        assertTrue(this.handler.execute(this.admin.asPlayer(), "spawncredits",
            new String[] {"set", "Admin", "5"}));

        assertEquals(Arrays.asList("PSP_STAFF:Admin:Admin:5", "PSP_AMOUNT:Admin:5"),
            this.admin.messages());
    }

    @Test
    void consoleWithPermissionCanModifyTargetAndReceivesStaffMessage() {
        TestConsoleSender console = new TestConsoleSender().permission("lazarus.spawncredits");

        assertTrue(this.handler.execute(console.asSender(), "spawncredits",
            new String[] {"add", "Target", "2"}));

        assertEquals(12, this.profiles.profileOf(this.target.asPlayer()).spawnCredits);
        assertEquals(Collections.singletonList("PSP_STAFF:Target:Console:12"),
            console.messages());
        assertEquals(Collections.singletonList("PSP_AMOUNT:Console:12"),
            this.target.messages());
    }

    @Test
    void tabCompletionUsesDefaultFallback() {
        assertNull(this.handler.tabComplete(this.admin.asPlayer(), "spawncredits",
            new String[0]));
    }
}
