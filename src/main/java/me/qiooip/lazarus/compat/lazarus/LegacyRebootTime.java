package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.reboot.api.RebootTime;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.StringUtils.FormatType;

public final class LegacyRebootTime implements RebootTime {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public String formatDurationWords(long millis) {
        return StringUtils.formatDurationWords(millis);
    }

    @Override
    public String formatScoreboard(int seconds) {
        return StringUtils.formatTime(seconds, FormatType.SECONDS_TO_MINUTES);
    }
}
