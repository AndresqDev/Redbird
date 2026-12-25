package me.qiooip.lazarus.modules.killstreak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyKillstreakBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyKillstreakBroadcastsTest {

    @Test
    void emptyMessageReturnsBeforeTouchingBukkit() {
        new LegacyKillstreakBroadcasts().sendMessage("");
    }
}
