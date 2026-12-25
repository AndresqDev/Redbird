package me.qiooip.lazarus.modules.freeze.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyFreezeBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyFreezeBroadcastsTest {

    @Test
    void emptyMessagesReturnBeforeTouchingBukkit() {
        LegacyFreezeBroadcasts broadcasts = new LegacyFreezeBroadcasts();

        broadcasts.sendStaffMessage("");
        broadcasts.sendMessage("");
    }
}
