package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicColors;
import me.qiooip.lazarus.utils.Color;

public final class LegacyDynamicColors implements DynamicColors {

    @Override
    public String translate(String value) {
        return Color.translate(value);
    }
}
