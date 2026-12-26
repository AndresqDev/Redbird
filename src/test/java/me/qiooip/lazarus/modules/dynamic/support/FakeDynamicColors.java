package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicColors;

import java.util.ArrayList;
import java.util.List;

public final class FakeDynamicColors implements DynamicColors {

    public final List<String> translated = new ArrayList<>();

    @Override
    public String translate(String value) {
        this.translated.add(value);
        return "C:" + value;
    }
}
