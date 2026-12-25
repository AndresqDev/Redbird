package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.purge.api.PurgeDurationParser;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyPurgeDurationParser implements PurgeDurationParser {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }
}
