package me.qiooip.lazarus.modules.reclaim.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyReclaimChatPrefix;
import me.qiooip.lazarus.handlers.chat.ChatHandler;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyReclaimChatPrefixTest {

    @Test
    void translatesChatHandlerPrefixForPlayer() throws Exception {
        Field field = ChatHandler.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);
        try {
            ChatHandler chatHandler = mock(ChatHandler.class);
            Player player = mock(Player.class);
            when(chatHandler.getPrefix(player)).thenReturn("&5Sup");
            field.set(null, chatHandler);

            assertEquals("§5Sup", new LegacyReclaimChatPrefix().rankPrefix(player));
        } finally {
            field.set(null, old);
        }
    }
}
