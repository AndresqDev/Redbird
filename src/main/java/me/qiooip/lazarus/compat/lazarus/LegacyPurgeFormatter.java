package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.purge.api.PurgeFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyPurgeFormatter implements PurgeFormatter {

    @Override
    public String formatDurationSeconds(int seconds) {
        return StringUtils.formatDurationWords(seconds * 1000L);
    }
}
