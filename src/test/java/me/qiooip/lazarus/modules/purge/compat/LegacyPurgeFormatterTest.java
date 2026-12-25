package me.qiooip.lazarus.modules.purge.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyPurgeFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyPurgeFormatterTest {

    @Test
    void delegatesToLegacyDurationWords() {
        LegacyPurgeFormatter formatter = new LegacyPurgeFormatter();
        for(int seconds : new int[]{0, 1, 59, 60, 3600, 3661, 90061}) {
            assertEquals(StringUtils.formatDurationWords(seconds * 1000L),
                formatter.formatDurationSeconds(seconds));
        }
        assertEquals("1 hour", formatter.formatDurationSeconds(3600));
        assertEquals("1 minute", formatter.formatDurationSeconds(60));
        assertEquals("0 seconds", formatter.formatDurationSeconds(0));
    }
}
