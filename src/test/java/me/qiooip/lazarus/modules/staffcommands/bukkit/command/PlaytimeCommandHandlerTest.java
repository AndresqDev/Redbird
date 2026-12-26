package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlaytimeCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final PlaytimeCommandHandler handler = new PlaytimeCommandHandler(this.messages, this.server,
        this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "playtime", new String[] { "Target" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void missingArgumentSendsUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.playtime");
        assertTrue(this.handler.execute(sender.sender(), "playtime", new String[0]));
        assertEquals(Arrays.asList("P:PLAYTIME_USAGE"), sender.messages());
    }

    @Test
    void unknownTargetSendsOfflineMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.playtime");
        assertTrue(this.handler.execute(sender.sender(), "playtime", new String[] { "Ghost" }));
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), sender.messages());
    }

    @Test
    void formatsTicksTimesFiftyMilliseconds() {
        TestSender sender = TestSender.player("Player", "lazarus.playtime");
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        when(target.getStatistic(Statistic.PLAY_ONE_TICK)).thenReturn(120);
        this.server.playersByName.put("Target", target);

        assertTrue(this.handler.execute(sender.sender(), "playtime", new String[] { "Target", "extra" }));

        assertEquals(Arrays.asList("P:PLAYTIME:D(6000):Target"), sender.messages());
        assertEquals(Arrays.asList(6000L), this.formatting.durationInputs);
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Player", "lazarus.playtime").sender(), "playtime", new String[] { "" }));
    }
}
