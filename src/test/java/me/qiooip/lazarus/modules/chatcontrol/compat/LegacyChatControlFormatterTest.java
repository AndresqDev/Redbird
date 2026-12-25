package me.qiooip.lazarus.modules.chatcontrol.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyChatControlFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyChatControlFormatterTest {

    @Test
    void parseSecondsAndFormatDurationDelegateToLegacyUtils() {
        LegacyChatControlFormatter formatter = new LegacyChatControlFormatter();

        assertEquals(-1, formatter.parseSeconds("abc"));
        assertEquals(0, formatter.parseSeconds("0s"));
        assertEquals(2, formatter.parseSeconds("2s"));
        assertEquals(60, formatter.parseSeconds("1m"));
        assertEquals(5, formatter.parseSeconds("-5"));
        assertEquals("0 seconds", formatter.formatDurationWords(0L));
        assertEquals("5 seconds", formatter.formatDurationWords(5000L));
    }
}
