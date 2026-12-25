package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMessagingPrefix;
import me.qiooip.lazarus.handlers.chat.ChatHandler;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyMessagingPrefixTest {

    @Test
    void prefixDelegatesToChatHandlerAndTranslatesColors() throws Exception {
        Field field = ChatHandler.class.getDeclaredField("instance");
        field.setAccessible(true);
        Object old = field.get(null);

        try {
            ChatHandler handler = mock(ChatHandler.class);
            TestMessagingPlayer player = new TestMessagingPlayer("Player");
            when(handler.getPrefix(player.asPlayer())).thenReturn("&c[Rank] &7");
            field.set(null, handler);

            assertEquals("§c[Rank] §7", new LegacyMessagingPrefix().prefix(player.asPlayer()));
        } finally {
            field.set(null, old);
        }
    }
}
