package me.qiooip.lazarus.modules.purge.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyPurgeDurationParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyPurgeDurationParserTest {

    @Test
    void parsesIntegersCompoundDurationsAndInvalidValuesLikeLegacy() {
        LegacyPurgeDurationParser parser = new LegacyPurgeDurationParser();
        assertEquals(3600, parser.parseSeconds("3600"));
        assertEquals(3600, parser.parseSeconds("1h"));
        assertEquals(60, parser.parseSeconds("1m"));
        assertEquals(3660, parser.parseSeconds("1h1m"));
        assertEquals(0, parser.parseSeconds("0s"));
        assertEquals(0, parser.parseSeconds("0"));
        assertEquals(-1, parser.parseSeconds("abc"));
        assertEquals(5, parser.parseSeconds("-5"));
    }
}
