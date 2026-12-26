package me.qiooip.lazarus.modules.topcommands.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyTopCommandsBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyTopCommandsBroadcastsTest {

    @Test
    void emptyMessageReturnsBeforeTouchingBukkit() {
        new LegacyTopCommandsBroadcasts().sendMessage("", "lazarus.report.receive");
    }
}
