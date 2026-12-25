package me.qiooip.lazarus.modules.chatcontrol.support;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeChatControlFormatter implements ChatControlFormatter {

    public int parseResult = -1;
    public String formattedDuration = "FORMATTED";
    public final List<String> parsed = new ArrayList<>();
    public final List<Long> formattedMillis = new ArrayList<>();

    @Override
    public int parseSeconds(String value) {
        this.parsed.add(value);
        return this.parseResult;
    }

    @Override
    public String formatDurationWords(long millis) {
        this.formattedMillis.add(millis);
        return this.formattedDuration;
    }
}
