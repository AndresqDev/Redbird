package me.qiooip.lazarus.modules.subclaim.bukkit.command;

import me.qiooip.lazarus.modules.subclaim.support.FakeSubclaimMessages;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubclaimCommandHandlerTest {

    @Test
    void permissionDeniedSendsNoPermissionAndNoUsage() {
        FakeSubclaimMessages messages = new FakeSubclaimMessages();
        SubclaimCommandHandler handler = new SubclaimCommandHandler(messages);
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.subclaim")).thenReturn(false);
        List<String> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());

        assertTrue(handler.execute(sender, "subclaim", new String[0]));
        assertEquals(Arrays.asList("PNO_PERM"), sent);
        assertNull(handler.tabComplete(sender, "subclaim", new String[0]));
    }

    @Test
    void permissionGrantedSendsCommandMessageLines() {
        FakeSubclaimMessages messages = new FakeSubclaimMessages();
        SubclaimCommandHandler handler = new SubclaimCommandHandler(messages);
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission("lazarus.subclaim")).thenReturn(true);
        List<String> sent = new ArrayList<>();
        doAnswer(invocation -> {
            sent.add(invocation.getArgument(0));
            return null;
        }).when(sender).sendMessage(anyString());

        assertTrue(handler.execute(sender, "subclaim", new String[] { "extra" }));
        assertEquals(Arrays.asList("c1", "c2"), sent);
        assertNull(handler.tabComplete(sender, "subclaim", new String[] { "x" }));
    }
}
