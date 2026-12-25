package me.qiooip.lazarus.modules.staffchat.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStaffChatBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyStaffChatBroadcastsTest {

    @Test
    void emptyMessageReturnsBeforeTouchingBukkit() {
        new LegacyStaffChatBroadcasts().sendStaffMessage("");
    }
}
