package me.qiooip.lazarus.modules.messaging.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyMessagingPrefix;
import me.qiooip.lazarus.modules.chat.api.ChatApi;
import me.qiooip.lazarus.modules.messaging.support.TestMessagingPlayer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyMessagingPrefixTest {

    @Test
    void prefixDelegatesToChatApiAndTranslatesColors() {
        ChatApi chat = mock(ChatApi.class);
        TestMessagingPlayer player = new TestMessagingPlayer("Player");
        when(chat.prefix(player.asPlayer())).thenReturn("&c[Rank] &7");

        assertEquals("§c[Rank] §7", new LegacyMessagingPrefix(chat).prefix(player.asPlayer()));
    }
}
