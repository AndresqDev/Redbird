package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.sotw.api.SotwTime;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;

public final class LegacySotwTime implements SotwTime {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public String formatTime(int seconds) {
        return StringUtils.formatTime(seconds, FormatType.SECONDS_TO_HOURS);
    }
}
