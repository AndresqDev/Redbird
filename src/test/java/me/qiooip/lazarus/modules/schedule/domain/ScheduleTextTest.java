package me.qiooip.lazarus.modules.schedule.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleTextTest {

    @Test
    void formatMillisMatchesLegacyFormatting() {
        assertEquals("0s", ScheduleText.formatMillis(0L));
        assertEquals("0s", ScheduleText.formatMillis(999L));
        assertEquals("1s", ScheduleText.formatMillis(1000L));
        assertEquals("59s", ScheduleText.formatMillis(59000L));
        assertEquals("1m", ScheduleText.formatMillis(60000L));
        assertEquals("1m 1s", ScheduleText.formatMillis(61000L));
        assertEquals("1h", ScheduleText.formatMillis(3600000L));
        assertEquals("1h 1s", ScheduleText.formatMillis(3601000L));
        assertEquals("1h 1m 1s", ScheduleText.formatMillis(3661000L));
        assertEquals("1d", ScheduleText.formatMillis(86400000L));
        assertEquals("1d 1h 1m 1s", ScheduleText.formatMillis(90061000L));
        assertEquals("2d 1s", ScheduleText.formatMillis(172801000L));
        assertEquals("0s", ScheduleText.formatMillis(-5000L));
    }

    @Test
    void capitalizeMatchesLegacyStringUtils() {
        assertEquals("Monday", ScheduleText.capitalize("monday"));
        assertEquals("A", ScheduleText.capitalize("a"));
        assertEquals("ABC", ScheduleText.capitalize("ABC"));
        assertThrows(StringIndexOutOfBoundsException.class, () -> ScheduleText.capitalize(""));
    }

    @Test
    void isIntegerUsesIntegerParseIntSemantics() {
        assertTrue(ScheduleText.isInteger("12"));
        assertTrue(ScheduleText.isInteger("-1"));
        assertTrue(ScheduleText.isInteger("+1"));
        assertFalse(ScheduleText.isInteger("1.0"));
        assertFalse(ScheduleText.isInteger("abc"));
        assertFalse(ScheduleText.isInteger(""));
        assertFalse(ScheduleText.isInteger(null));
        assertFalse(ScheduleText.isInteger("999999999999"));
    }

    @Test
    void isTimeValidAcceptsHoursAndMinutesWithLegacySplitBehavior() {
        assertTrue(ScheduleText.isTimeValid("11:47"));
        assertTrue(ScheduleText.isTimeValid("0:0"));
        assertTrue(ScheduleText.isTimeValid("23:59"));
        assertTrue(ScheduleText.isTimeValid("1:2:3"));
        assertTrue(ScheduleText.isTimeValid("12"));
        assertTrue(ScheduleText.isTimeValid("0"));
        assertTrue(ScheduleText.isTimeValid("23"));

        assertFalse(ScheduleText.isTimeValid("24:00"));
        assertFalse(ScheduleText.isTimeValid("12:60"));
        assertFalse(ScheduleText.isTimeValid("-1:00"));
        assertFalse(ScheduleText.isTimeValid("12:-1"));
        assertFalse(ScheduleText.isTimeValid("24"));
        assertFalse(ScheduleText.isTimeValid("-1"));
        assertFalse(ScheduleText.isTimeValid("abc"));
        assertFalse(ScheduleText.isTimeValid("ab:cd"));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> ScheduleText.isTimeValid("1:"));
    }

    @Test
    void normalizeTimeAppendsZeroMinutesWhenMissing() {
        assertEquals("11:00", ScheduleText.normalizeTime("11"));
        assertEquals("11:47", ScheduleText.normalizeTime("11:47"));
        assertEquals("11:47:00", ScheduleText.normalizeTime("11:47:00"));
    }
}
