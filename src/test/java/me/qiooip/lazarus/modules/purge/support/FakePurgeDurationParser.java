package me.qiooip.lazarus.modules.purge.support;

import me.qiooip.lazarus.modules.purge.api.PurgeDurationParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakePurgeDurationParser implements PurgeDurationParser {

    public final Map<String, Integer> values = new HashMap<>();
    public final List<String> parsed = new ArrayList<>();

    public FakePurgeDurationParser put(String token, int value) {
        this.values.put(token, value);
        return this;
    }

    @Override
    public int parseSeconds(String value) {
        this.parsed.add(value);
        Integer parsedValue = this.values.get(value);
        return parsedValue != null ? parsedValue : -1;
    }
}
