package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffUserdata;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LastKillsCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffUserdata userdata = new FakeStaffUserdata();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final LastKillsCommandHandler handler = new LastKillsCommandHandler(this.messages, this.server,
        this.userdata, this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "lastkills", new String[] { "Target" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void missingArgumentSendsUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastkills");
        assertTrue(this.handler.execute(sender.sender(), "lastkills", new String[0]));
        assertEquals(Arrays.asList("P:LAST_KILLS_USAGE"), sender.messages());
    }

    @Test
    void unknownTargetSendsOfflineMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastkills");
        assertTrue(this.handler.execute(sender.sender(), "lastkills", new String[] { "Ghost" }));
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), sender.messages());
    }

    @Test
    void emptyHistorySendsNoKillsMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastkills");
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        this.server.playersByName.put("Target", target);

        assertTrue(this.handler.execute(sender.sender(), "lastkills", new String[] { "Target" }));

        assertEquals(Arrays.asList("P:LAST_KILLS_EMPTY:Target"), sender.messages());
        assertEquals(Arrays.asList("lastKills:Target"), this.userdata.trace);
    }

    @Test
    void historySendsBlankHeaderEntriesAndBlankFooter() {
        TestSender sender = TestSender.player("Player", "lazarus.lastkills");
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        this.server.playersByName.put("Target", target);
        this.userdata.lastKills.addAll(Arrays.asList("first", "second"));

        assertTrue(this.handler.execute(sender.sender(), "lastkills", new String[] { "Target", "ignored" }));

        assertEquals(Arrays.asList("", "LAST_KILLS_HEADER:Target", "LAST_KILLS_ENTRY:T(first)",
            "LAST_KILLS_ENTRY:T(second)", ""), sender.messages());
        assertEquals(Arrays.asList("first", "second"), this.formatting.translateInputs);
        assertEquals(Arrays.asList("lastKills:Target"), this.userdata.trace);
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        Player player = TestSender.player("Player", "lazarus.lastkills").player();
        assertNull(this.handler.tabComplete(player, "lastkills", new String[] { "" }));
    }
}
