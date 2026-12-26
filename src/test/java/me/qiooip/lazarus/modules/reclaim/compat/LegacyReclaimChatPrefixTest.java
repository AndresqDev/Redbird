package me.qiooip.lazarus.modules.reclaim.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyReclaimChatPrefix;
import me.qiooip.lazarus.modules.chat.api.ChatApi;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LegacyReclaimChatPrefixTest {

    @Test
    void translatesChatApiPrefixForPlayer() {
        ChatApi chat = mock(ChatApi.class);
        Player player = mock(Player.class);
        when(chat.prefix(player)).thenReturn("&5Sup");

        assertEquals("§5Sup", new LegacyReclaimChatPrefix(chat).rankPrefix(player));
    }
}
