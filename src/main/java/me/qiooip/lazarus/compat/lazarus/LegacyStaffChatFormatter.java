package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyStaffChatFormatter implements StaffChatFormatter {

    @Override
    public String joinArguments(String[] args, String delimiter, int start) {
        return StringUtils.joinArray(args, delimiter, start);
    }
}
