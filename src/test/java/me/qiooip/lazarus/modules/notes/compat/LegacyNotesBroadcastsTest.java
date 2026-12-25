package me.qiooip.lazarus.modules.notes.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyNotesBroadcasts;
import org.junit.jupiter.api.Test;

class LegacyNotesBroadcastsTest {

    @Test
    void emptyStaffMessageReturnsBeforeTouchingBukkit() {
        new LegacyNotesBroadcasts().sendStaffMessage("");
    }
}
