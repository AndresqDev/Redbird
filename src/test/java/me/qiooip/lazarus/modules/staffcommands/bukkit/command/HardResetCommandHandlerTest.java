package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffReset;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffUserdata;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HardResetCommandHandlerTest {

    private static final String BAR = "log:&4===&c=============================================&4===";

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffReset reset = new FakeStaffReset();
    private final FakeStaffUserdata userdata = new FakeStaffUserdata();
    private final HardResetCommandHandler handler = new HardResetCommandHandler(this.messages, this.reset,
        this.userdata);

    private void useSharedTrace() {
        List<String> trace = new ArrayList<>();
        this.reset.trace = trace;
        this.userdata.trace = trace;
    }

    @Test
    void permissionDeniedSendsNoPermissionBeforeConsoleCheck() {
        TestSender player = TestSender.player("Player");
        assertTrue(this.handler.execute(player.sender(), "hardreset", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), player.messages());
    }

    @Test
    void nonConsoleWithPermissionSendsConsoleOnly() {
        TestSender player = TestSender.player("Player", "lazarus.hardreset");
        assertTrue(this.handler.execute(player.sender(), "hardreset", new String[0]));
        assertEquals(Arrays.asList("P:CONSOLE_ONLY"), player.messages());
        assertTrue(this.reset.trace.isEmpty());
    }

    @Test
    void consoleWithoutArgumentsSendsUsage() {
        TestSender console = TestSender.console("lazarus.hardreset");
        assertTrue(this.handler.execute(console.sender(), "hardreset", new String[0]));
        assertEquals(Arrays.asList("HR_USAGE_1", "HR_USAGE_2"), console.messages());
    }

    @Test
    void unknownActionSendsUsage() {
        TestSender console = TestSender.console("lazarus.hardreset");
        assertTrue(this.handler.execute(console.sender(), "hardreset", new String[] { "bogus" }));
        assertEquals(Arrays.asList("HR_USAGE_1", "HR_USAGE_2"), console.messages());
        assertTrue(this.reset.trace.isEmpty());
    }

    @Test
    void playerFactionsBranchRunsClaimsThenFactionsBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.useSharedTrace();
        this.handler.execute(console.sender(), "hardreset", new String[] { "PLAYERFACTIONS" });
        assertEquals(Arrays.asList(BAR, "deletePlayerFactionClaims", "deleteAllPlayerFactions", BAR),
            this.reset.trace);
    }

    @Test
    void factionPointsBranchRunsPointsBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.handler.execute(console.sender(), "hardreset", new String[] { "factionpoints" });
        assertEquals(Arrays.asList(BAR, "resetPlayerFactionPoints", BAR), this.reset.trace);
    }

    @Test
    void userdataBranchDelegatesDeleteAllBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.useSharedTrace();
        this.handler.execute(console.sender(), "hardreset", new String[] { "userdata" });
        assertEquals(Arrays.asList(BAR, "deleteAllUserdata", BAR), this.reset.trace);
    }

    @Test
    void timersBranchDelegatesDeleteAllBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.handler.execute(console.sender(), "hardreset", new String[] { "timers" });
        assertEquals(Arrays.asList(BAR, "deleteAllTimers", BAR), this.reset.trace);
    }

    @Test
    void deathbansBranchDelegatesDeleteAllBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.handler.execute(console.sender(), "hardreset", new String[] { "deathbans" });
        assertEquals(Arrays.asList(BAR, "deleteAllDeathbans", BAR), this.reset.trace);
    }

    @Test
    void leaderboardsBranchDelegatesDeleteAllBetweenLogs() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.handler.execute(console.sender(), "hardreset", new String[] { "leaderboards" });
        assertEquals(Arrays.asList(BAR, "deleteAllLeaderboards", BAR), this.reset.trace);
    }

    @Test
    void allBranchRunsEveryDeletionInLegacyOrder() {
        TestSender console = TestSender.console("lazarus.hardreset");
        this.useSharedTrace();
        this.handler.execute(console.sender(), "hardreset", new String[] { "all" });
        assertEquals(Arrays.asList(BAR, "deletePlayerFactionClaims", "deleteAllPlayerFactions",
            "deleteAllUserdata", "deleteAllDeathbans", "deleteAllLeaderboards", "deleteAllTimers", BAR),
            this.reset.trace);
    }

    @Test
    void tabCompletionReturnsEveryResetTypeForConsole() {
        TestSender console = TestSender.console("lazarus.hardreset");
        assertEquals(Arrays.asList("playerfactions", "factionpoints", "userdata", "timers", "deathbans",
            "leaderboards", "all"), this.handler.tabComplete(console.sender(), "hardreset", new String[] { "" }));
    }

    @Test
    void tabCompletionFiltersLowercasedPrefix() {
        TestSender console = TestSender.console("lazarus.hardreset");
        assertEquals(Collections.singletonList("userdata"),
            this.handler.tabComplete(console.sender(), "hardreset", new String[] { "U" }));
        assertEquals(Collections.singletonList("timers"),
            this.handler.tabComplete(console.sender(), "hardreset", new String[] { "T" }));
        assertEquals(Collections.singletonList("leaderboards"),
            this.handler.tabComplete(console.sender(), "hardreset", new String[] { "le" }));
        assertEquals(Collections.singletonList("all"),
            this.handler.tabComplete(console.sender(), "hardreset", new String[] { "a" }));
        assertTrue(this.handler.tabComplete(console.sender(), "hardreset", new String[] { "z" }).isEmpty());
    }

    @Test
    void tabCompletionReturnsEmptyListForOtherArgumentsOrPlayers() {
        TestSender console = TestSender.console("lazarus.hardreset");
        TestSender player = TestSender.player("Player", "lazarus.hardreset");
        assertTrue(this.handler.tabComplete(console.sender(), "hardreset", new String[0]).isEmpty());
        assertTrue(this.handler.tabComplete(console.sender(), "hardreset", new String[] { "u", "x" }).isEmpty());
        assertTrue(this.handler.tabComplete(player.sender(), "hardreset", new String[] { "u" }).isEmpty());
    }
}
