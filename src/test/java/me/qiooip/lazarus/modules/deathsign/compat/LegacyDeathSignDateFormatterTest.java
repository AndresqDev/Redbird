package me.qiooip.lazarus.modules.deathsign.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyDeathSignDateFormatter;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDeathSignDateFormatterTest {

    @Test
    void formatsTimestampWithLiveConfigPatternAndTimezone() {
        String oldPattern = Config.DATE_FORMAT;
        TimeZone oldTimezone = Config.TIMEZONE;
        try {
            Config.DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
            Config.TIMEZONE = TimeZone.getTimeZone("UTC");
            LegacyDeathSignDateFormatter formatter = new LegacyDeathSignDateFormatter();
            assertEquals("1970-01-01 00:00:00", formatter.format(0L));

            Config.DATE_FORMAT = "yyyy";
            assertEquals("1970", formatter.format(0L));
            assertEquals("2000", formatter.format(946684800000L));
        } finally {
            Config.DATE_FORMAT = oldPattern;
            Config.TIMEZONE = oldTimezone;
        }
    }
}
