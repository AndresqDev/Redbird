package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;

public final class LegacyGoldenAppleFormatter implements GoldenAppleFormatter {

    @Override
    public String normalTime(int seconds) {
        return StringUtils.formatTime(seconds, FormatType.SECONDS_TO_MINUTES);
    }

    @Override
    public String enchantedTime(int seconds) {
        return StringUtils.formatTime(seconds, FormatType.SECONDS_TO_HOURS);
    }
}
