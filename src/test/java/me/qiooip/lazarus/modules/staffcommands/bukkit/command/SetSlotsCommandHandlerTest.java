package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffBroadcasts;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffFormatting;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SetSlotsCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffBroadcasts broadcasts = new FakeStaffBroadcasts();
    private final SetSlotsCommandHandler handler = new SetSlotsCommandHandler(this.messages, this.formatting,
        this.server, this.broadcasts);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "setslots", new String[] { "20" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void missingArgumentSendsUsage() {
        TestSender sender = TestSender.player("Admin", "lazarus.setslots");
        assertTrue(this.handler.execute(sender.sender(), "setslots", new String[0]));
        assertEquals(Arrays.asList("P:SET_SLOTS_USAGE"), sender.messages());
    }

    @Test
    void invalidNumberSendsInvalidNumber() {
        TestSender sender = TestSender.player("Admin", "lazarus.setslots");
        assertTrue(this.handler.execute(sender.sender(), "setslots", new String[] { "12x" }));
        assertEquals(Arrays.asList("P:INVALID_NUMBER"), sender.messages());
        assertTrue(this.server.changedSlots.isEmpty());
        assertTrue(this.broadcasts.messages.isEmpty());
    }

    @Test
    void successChangesSlotsAndBroadcastsEachLineReplaced() {
        TestSender sender = TestSender.player("Admin", "lazarus.setslots");
        assertTrue(this.handler.execute(sender.sender(), "setslots", new String[] { "30", "ignored" }));

        assertEquals(Collections.singletonList(30), this.server.changedSlots);
        assertEquals(Arrays.asList("SLOTS_1:30:Admin", "SLOTS_2:30"), this.broadcasts.messages);
        assertTrue(sender.messages().isEmpty());
    }

    @Test
    void negativeValueUsesAbsoluteValue() {
        TestSender sender = TestSender.player("Admin", "lazarus.setslots");
        this.handler.execute(sender.sender(), "setslots", new String[] { "-42" });
        assertEquals(Collections.singletonList(42), this.server.changedSlots);
        assertEquals(Arrays.asList("SLOTS_1:42:Admin", "SLOTS_2:42"), this.broadcasts.messages);
    }

    @Test
    void minimumIntegerStaysNegativeAfterMathAbs() {
        TestSender sender = TestSender.player("Admin", "lazarus.setslots");
        this.handler.execute(sender.sender(), "setslots", new String[] { "-2147483648" });
        assertEquals(Collections.singletonList(Integer.MIN_VALUE), this.server.changedSlots);
        assertEquals(Arrays.asList("SLOTS_1:-2147483648:Admin", "SLOTS_2:-2147483648"),
            this.broadcasts.messages);
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Admin", "lazarus.setslots").sender(), "setslots", new String[] { "" }));
    }
}
