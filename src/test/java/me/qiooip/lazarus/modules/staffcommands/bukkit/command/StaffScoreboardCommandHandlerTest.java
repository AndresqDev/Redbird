package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffScoreboards;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StaffScoreboardCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffScoreboards scoreboards = new FakeStaffScoreboards();
    private final StaffScoreboardCommandHandler handler = new StaffScoreboardCommandHandler(this.messages,
        this.scoreboards);

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestSender console = TestSender.console();
        assertTrue(this.handler.execute(console.sender(), "staffscoreboard", new String[0]));
        assertEquals(Arrays.asList("P:PLAYERS_ONLY"), console.messages());
    }

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "staffscoreboard", new String[0]));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void togglesScoreboardAndIgnoresArguments() {
        TestSender sender = TestSender.player("Player", "lazarus.staffscoreboard");
        assertTrue(this.handler.execute(sender.sender(), "staffscoreboard", new String[] { "extra" }));
        assertEquals(Arrays.asList("Player"), this.scoreboards.toggled);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.staffscoreboard").sender(), "staffscoreboard", new String[0]));
    }
}
