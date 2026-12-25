package me.qiooip.lazarus.modules.stattrak.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyStattrakDateFormatter;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyStattrakDateFormatterTest {

    @Test
    void formatsTimestampWithLivePatternTimezoneAndEnglishLocale() {
        String oldPattern = Config.DATE_FORMAT;
        TimeZone oldTimezone = Config.TIMEZONE;
        try {
            Config.DATE_FORMAT = "dd MMM yyyy HH:mm:ss";
            Config.TIMEZONE = TimeZone.getTimeZone("UTC");
            LegacyStattrakDateFormatter formatter = new LegacyStattrakDateFormatter();
            assertEquals("01 Jan 1970 00:00:00", formatter.format(0L));

            Config.DATE_FORMAT = "yyyy";
            assertEquals("2000", formatter.format(946684800000L));
        } finally {
            Config.DATE_FORMAT = oldPattern;
            Config.TIMEZONE = oldTimezone;
        }
    }
}
