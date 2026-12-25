package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyChatControlFormatter implements ChatControlFormatter {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }

    @Override
    public String formatDurationWords(long millis) {
        return StringUtils.formatDurationWords(millis);
    }
}
