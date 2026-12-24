package me.qiooip.lazarus.modules.kits.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitDurationParserTest {

    @Test
    void parsesIntegerHelpersLikeLegacy() {
        assertEquals(Integer.valueOf(12), KitDurationParser.tryParseInteger("12"));
        assertEquals(Integer.valueOf(-1), KitDurationParser.tryParseInteger("-1"));
        assertNull(KitDurationParser.tryParseInteger("12s"));
        assertNull(KitDurationParser.tryParseInteger(""));
        assertTrue(KitDurationParser.isInteger("0"));
        assertTrue(KitDurationParser.isInteger("-42"));
        assertFalse(KitDurationParser.isInteger("0s"));
        assertFalse(KitDurationParser.isInteger(""));
    }

    @Test
    void parsesPlainIntegerSecondsWithAbsoluteValue() {
        assertEquals(0, KitDurationParser.parseSeconds("0"));
        assertEquals(30, KitDurationParser.parseSeconds("30"));
        assertEquals(5, KitDurationParser.parseSeconds("-5"));
        assertEquals(1, KitDurationParser.parseSeconds("-1"));
    }

    @Test
    void parsesZeroSecondsString() {
        assertEquals(0, KitDurationParser.parseSeconds("0s"));
        assertEquals(0, KitDurationParser.parseSeconds("0S"));
    }

    @Test
    void parsesDayHourMinuteSecondUnitsInOrder() {
        assertEquals(86_400, KitDurationParser.parseSeconds("1d"));
        assertEquals(9_000, KitDurationParser.parseSeconds("2h30m"));
        assertEquals(5_410, KitDurationParser.parseSeconds("1h30m10s"));
        assertEquals(600, KitDurationParser.parseSeconds("10M"));
        assertEquals(120, KitDurationParser.parseSeconds("-2m"));
        assertEquals(43_200, KitDurationParser.parseSeconds("12h"));
    }

    @Test
    void returnsMinusOneForInvalidOrZeroDurations() {
        assertEquals(-1, KitDurationParser.parseSeconds("abc"));
        assertEquals(-1, KitDurationParser.parseSeconds(""));
        assertEquals(-1, KitDurationParser.parseSeconds("1x"));
        assertEquals(-1, KitDurationParser.parseSeconds("d5"));
        assertEquals(-1, KitDurationParser.parseSeconds("0h"));
    }

    @Test
    void trailingUnitWithoutNumberThrowsArrayIndexOutOfBoundsLikeLegacy() {
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> KitDurationParser.parseSeconds("m"));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> KitDurationParser.parseSeconds("s"));
    }
}
