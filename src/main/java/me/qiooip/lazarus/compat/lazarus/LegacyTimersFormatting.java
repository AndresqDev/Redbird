package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.timers.api.TimersFormatting;
import me.qiooip.lazarus.modules.timers.api.TimersTimeFormat;
import me.qiooip.lazarus.utils.Color;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyTimersFormatting implements TimersFormatting {

    @Override
    public String formatTime(long millis, TimersTimeFormat format) {
        switch(format) {
            case MILLIS_TO_SECONDS:
                return StringUtils.formatTime(millis, StringUtils.FormatType.MILLIS_TO_SECONDS);
            case MILLIS_TO_MINUTES:
                return StringUtils.formatTime(millis, StringUtils.FormatType.MILLIS_TO_MINUTES);
            case MILLIS_TO_HOURS:
                return StringUtils.formatTime(millis, StringUtils.FormatType.MILLIS_TO_HOURS);
            case SECONDS_TO_MINUTES:
                return StringUtils.formatTime(millis, StringUtils.FormatType.SECONDS_TO_MINUTES);
            case SECONDS_TO_HOURS:
                return StringUtils.formatTime(millis, StringUtils.FormatType.SECONDS_TO_HOURS);
            default:
                return "";
        }
    }

    @Override
    public String translateColors(String text) {
        return Color.translate(text);
    }
}
