package me.qiooip.lazarus.modules.chatcontrol.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatControlBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyChatControlBroadcastsTest {

    @Test
    void emptyMessageReturnsBeforeTouchingBukkit() {
        new LegacyChatControlBroadcasts().sendMessage("");
    }
}
