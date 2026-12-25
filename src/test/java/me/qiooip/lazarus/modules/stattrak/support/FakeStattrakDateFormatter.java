package me.qiooip.lazarus.modules.stattrak.support;

import me.qiooip.lazarus.modules.stattrak.api.StattrakDateFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeStattrakDateFormatter implements StattrakDateFormatter {

    public String prefix = "D:";
    public final List<Long> timestamps = new ArrayList<>();

    @Override
    public String format(long timestamp) {
        this.timestamps.add(timestamp);
        return this.prefix + timestamp;
    }
}
