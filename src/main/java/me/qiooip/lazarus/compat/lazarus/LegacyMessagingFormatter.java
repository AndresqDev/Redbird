package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.messaging.api.MessagingFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyMessagingFormatter implements MessagingFormatter {

    @Override
    public String joinArguments(String[] args, String delimiter, int start) {
        return StringUtils.joinArray(args, delimiter, start);
    }
}
