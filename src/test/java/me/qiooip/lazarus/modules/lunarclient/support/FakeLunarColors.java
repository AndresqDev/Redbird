package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarColors;

import java.util.ArrayList;
import java.util.List;

public final class FakeLunarColors implements LunarColors {

    public final List<String> translated = new ArrayList<>();

    @Override
    public String translate(String text) {
        this.translated.add(text);
        return text == null ? null : text.replace('&', '§');
    }
}
