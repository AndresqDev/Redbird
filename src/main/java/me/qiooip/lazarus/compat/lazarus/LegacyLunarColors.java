package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.lunarclient.api.LunarColors;
import me.qiooip.lazarus.utils.Color;

public final class LegacyLunarColors implements LunarColors {

    @Override
    public String translate(String text) {
        return Color.translate(text);
    }
}
