package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatColors;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatColors implements ChatColors {

    public final List<String> translated = new ArrayList<>();

    @Override
    public String translate(String value) {
        this.translated.add(value);
        return value.replace('&', '\u00a7');
    }
}
