package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.chat.api.ChatColors;
import me.qiooip.lazarus.utils.Color;

public final class LegacyChatColors implements ChatColors {

    @Override
    public String translate(String value) {
        return Color.translate(value);
    }
}
