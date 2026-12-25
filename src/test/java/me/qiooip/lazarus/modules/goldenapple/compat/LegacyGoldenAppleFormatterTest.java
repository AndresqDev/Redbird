package me.qiooip.lazarus.modules.goldenapple.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleFormatter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyGoldenAppleFormatterTest {

    @Test
    void formatsMinutesAndHoursLikeLegacyStringUtils() {
        LegacyGoldenAppleFormatter formatter = new LegacyGoldenAppleFormatter();

        assertEquals("00:09", formatter.normalTime(9));
        assertEquals("00:59", formatter.normalTime(59));
        assertEquals("01:00", formatter.normalTime(60));
        assertEquals("02:00", formatter.normalTime(120));
        assertEquals("60:00", formatter.normalTime(3600));
        assertEquals("00:00:09", formatter.enchantedTime(9));
        assertEquals("00:00:59", formatter.enchantedTime(59));
        assertEquals("00:01:00", formatter.enchantedTime(60));
        assertEquals("01:00:00", formatter.enchantedTime(3600));
        assertEquals("01:01:01", formatter.enchantedTime(3661));
        assertEquals("02:00:00", formatter.enchantedTime(7200));
    }
}
