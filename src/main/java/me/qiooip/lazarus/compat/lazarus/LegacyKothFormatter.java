package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.games.Placeholder;
import me.qiooip.lazarus.games.koth.KothData;
import me.qiooip.lazarus.games.koth.RunningKoth;
import me.qiooip.lazarus.modules.koth.api.KothFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyKothFormatter implements KothFormatter {

    @Override
    public String formatRunning(RunningKoth koth, String message) {
        return Placeholder.RunningKothReplacer.parse(koth, message);
    }

    @Override
    public String formatKoth(KothData koth, String message) {
        return Placeholder.KothReplacer.parse(koth, message);
    }

    @Override
    public String formatDuration(int seconds) {
        return StringUtils.formatTime(seconds, StringUtils.FormatType.SECONDS_TO_MINUTES);
    }

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
