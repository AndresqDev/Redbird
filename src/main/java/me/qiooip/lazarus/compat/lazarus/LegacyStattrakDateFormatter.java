package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.stattrak.api.StattrakDateFormatter;
import org.apache.commons.lang.time.FastDateFormat;

import java.util.Locale;

public final class LegacyStattrakDateFormatter implements StattrakDateFormatter {

    @Override
    public String format(long timestamp) {
        return FastDateFormat.getInstance(Config.DATE_FORMAT, Config.TIMEZONE, Locale.ENGLISH)
            .format(timestamp);
    }
}
