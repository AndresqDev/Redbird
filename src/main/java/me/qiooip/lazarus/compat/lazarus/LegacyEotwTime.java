package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.eotw.api.EotwTime;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyEotwTime implements EotwTime {

    @Override
    public int parseSeconds(String value) {
        return StringUtils.parseSeconds(value);
    }
}
