package me.qiooip.lazarus.modules.staffcommands.bukkit.command;

import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffMessages;
import me.qiooip.lazarus.modules.staffcommands.support.FakeStaffServer;
import me.qiooip.lazarus.modules.staffcommands.support.TestSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CopyInventoryCommandHandlerTest {

    private final FakeStaffMessages messages = new FakeStaffMessages();
    private final FakeStaffServer server = new FakeStaffServer();
    private final CopyInventoryCommandHandler handler = new CopyInventoryCommandHandler(this.messages, this.server);

    @Test
    void consoleIsRejectedBeforePermissionCheck() {
        TestSender console = TestSender.console();
        assertTrue(this.handler.execute(console.sender(), "copyinv", new String[0]));
        assertEquals(Arrays.asList("P:PLAYERS_ONLY"), console.messages());
    }

    @Test
    void playerWithoutPermissionIsRejected() {
        TestSender player = TestSender.player("Player");
        assertTrue(this.handler.execute(player.sender(), "copyinv", new String[] { "Target" }));
        assertEquals(Arrays.asList("P:NO_PERMISSION"), player.messages());
    }

    @Test
    void missingArgumentSendsUsage() {
        TestSender player = TestSender.player("Player", "lazarus.copyinv");
        assertTrue(this.handler.execute(player.sender(), "copyinv", new String[0]));
        assertEquals(Arrays.asList("P:COPY_USAGE"), player.messages());
    }

    @Test
    void unknownTargetSendsOfflineMessage() {
        TestSender player = TestSender.player("Player", "lazarus.copyinv");
        assertTrue(this.handler.execute(player.sender(), "copyinv", new String[] { "Ghost" }));
        assertEquals(Arrays.asList("P:NOT_ONLINE:Ghost"), player.messages());
    }

    @Test
    void copiesContentsAndArmorThenSendsMessage() {
        TestSender sender = TestSender.player("Player", "lazarus.copyinv");
        Player target = mock(Player.class);
        PlayerInventory senderInventory = mock(PlayerInventory.class);
        PlayerInventory targetInventory = mock(PlayerInventory.class);
        ItemStack[] contents = new ItemStack[] { mock(ItemStack.class) };
        ItemStack[] armor = new ItemStack[] { mock(ItemStack.class), mock(ItemStack.class) };
        when(target.getName()).thenReturn("Target");
        when(target.getInventory()).thenReturn(targetInventory);
        when(targetInventory.getContents()).thenReturn(contents);
        when(targetInventory.getArmorContents()).thenReturn(armor);
        when(sender.player().getInventory()).thenReturn(senderInventory);
        this.server.playersByName.put("Target", target);

        assertTrue(this.handler.execute(sender.sender(), "copyinv", new String[] { "Target", "ignored" }));

        verify(senderInventory).setContents(contents);
        verify(senderInventory).setArmorContents(armor);
        assertEquals(Arrays.asList("P:COPIED:Target"), sender.messages());
    }

    @Test
    void tabCompletionFallsBackToDefault() {
        CommandSender sender = TestSender.player("Player", "lazarus.copyinv").sender();
        assertNull(this.handler.tabComplete(sender, "copyinv", new String[] { "" }));
        assertNull(this.handler.tabComplete(sender, "copyinv", new String[0]));
    }
}
