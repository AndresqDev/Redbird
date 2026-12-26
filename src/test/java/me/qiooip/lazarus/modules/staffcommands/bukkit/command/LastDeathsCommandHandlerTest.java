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

class LastDeathsCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffUserdata userdata = new FakeStaffUserdata();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final LastDeathsCommandHandler handler = new LastDeathsCommandHandler(this.messages, this.server,
        this.userdata, this.formatting);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "lastdeaths", new String[] { "Target" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void missingArgumentSendsUsage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastdeaths");
        assertTrue(this.handler.execute(sender.sender(), "lastdeaths", new String[0]));
        assertEquals(Arrays.asList("P:LAST_DEATHS_USAGE"), sender.messages());
    }

    @Test
    void unknownTargetSendsOfflineMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastdeaths");
        assertTrue(this.handler.execute(sender.sender(), "lastdeaths", new String[] { "Ghost" }));
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), sender.messages());
    }

    @Test
    void emptyHistorySendsNoDeathsMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.lastdeaths");
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        this.server.playersByName.put("Target", target);

        assertTrue(this.handler.execute(sender.sender(), "lastdeaths", new String[] { "Target" }));

        assertEquals(Arrays.asList("P:LAST_DEATHS_EMPTY:Target"), sender.messages());
        assertEquals(Arrays.asList("lastDeaths:Target"), this.userdata.trace);
    }

    @Test
    void historySendsBlankHeaderEntriesAndBlankFooter() {
        TestSender sender = TestSender.player("Player", "lazarus.lastdeaths");
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        this.server.playersByName.put("Target", target);
        this.userdata.lastDeaths.addAll(Arrays.asList("first", "second"));

        assertTrue(this.handler.execute(sender.sender(), "lastdeaths", new String[] { "Target", "ignored" }));

        assertEquals(Arrays.asList("", "LAST_DEATHS_HEADER:Target", "LAST_DEATHS_ENTRY:T(first)",
            "LAST_DEATHS_ENTRY:T(second)", ""), sender.messages());
        assertEquals(Arrays.asList("first", "second"), this.formatting.translateInputs);
        assertEquals(Arrays.asList("lastDeaths:Target"), this.userdata.trace);
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        Player player = TestSender.player("Player", "lazarus.lastdeaths").player();
        assertNull(this.handler.tabComplete(player, "lastdeaths", new String[] { "" }));
    }
}
