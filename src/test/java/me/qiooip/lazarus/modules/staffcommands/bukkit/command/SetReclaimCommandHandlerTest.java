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

class SetReclaimCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final FakeStaffFormatting formatting = new FakeStaffFormatting();
    private final FakeStaffUserdata userdata = new FakeStaffUserdata();
    private final SetReclaimCommandHandler handler = new SetReclaimCommandHandler(this.messages, this.server,
        this.formatting, this.userdata);

    @Test
    void permissionDeniedSendsNoPermission() {
        TestSender sender = TestSender.player("Player");
        assertTrue(this.handler.execute(sender.sender(), "setreclaim", new String[] { "Target", "true" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), sender.messages());
    }

    @Test
    void fewerThanTwoArgumentsSendUsage() {
        TestSender sender = TestSender.player("Admin", "lazarus.setreclaim");
        this.handler.execute(sender.sender(), "setreclaim", new String[0]);
        this.handler.execute(sender.sender(), "setreclaim", new String[] { "Target" });
        assertEquals(Arrays.asList("P:SET_RECLAIM_USAGE", "P:SET_RECLAIM_USAGE"), sender.messages());
    }

    @Test
    void unknownTargetIsCheckedBeforeBooleanValidation() {
        TestSender sender = TestSender.player("Admin", "lazarus.setreclaim");
        this.handler.execute(sender.sender(), "setreclaim", new String[] { "Ghost", "maybe" });
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), sender.messages());
        assertTrue(this.userdata.trace.isEmpty());
    }

    @Test
    void invalidBooleanSendsMessageWithoutChangingUserdata() {
        TestSender sender = TestSender.player("Admin", "lazarus.setreclaim");
        Player target = this.addTarget();
        this.handler.execute(sender.sender(), "setreclaim", new String[] { "Target", "maybe" });
        assertEquals(Arrays.asList("P:SET_RECLAIM_INVALID"), sender.messages());
        assertTrue(this.userdata.trace.isEmpty());
        assertEquals("Target", target.getName());
    }

    @Test
    void validTrueUpdatesReclaimAndUsesReturnedState() {
        TestSender sender = TestSender.player("Admin", "lazarus.setreclaim");
        this.addTarget();
        this.userdata.reclaimResult = true;
        this.handler.execute(sender.sender(), "setreclaim", new String[] { "Target", "TRUE", "ignored" });
        assertEquals(Arrays.asList("P:RECLAIM_USED:Target"), sender.messages());
        assertEquals(Arrays.asList("setReclaimUsed:Target:true"), this.userdata.trace);
    }

    @Test
    void validFalseUpdatesReclaimAndUsesReturnedState() {
        TestSender sender = TestSender.player("Admin", "lazarus.setreclaim");
        this.addTarget();
        this.userdata.reclaimResult = false;
        this.handler.execute(sender.sender(), "setreclaim", new String[] { "Target", "false" });
        assertEquals(Arrays.asList("P:RECLAIM_NOT_USED:Target"), sender.messages());
        assertEquals(Arrays.asList("setReclaimUsed:Target:false"), this.userdata.trace);
    }

    private Player addTarget() {
        Player target = mock(Player.class);
        when(target.getName()).thenReturn("Target");
        this.server.playersByName.put("Target", target);
        return target;
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        assertNull(this.handler.tabComplete(TestSender.player("Admin", "lazarus.setreclaim").sender(), "setreclaim", new String[] { "" }));
    }
}
