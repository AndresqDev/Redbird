package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.bottle.api.BottleFormatter;
import me.qiooip.lazarus.utils.StringUtils;

public final class LegacyBottleFormatter implements BottleFormatter {

    @Override
    public boolean isInteger(String value) {
        return StringUtils.isInteger(value);
    }
}
