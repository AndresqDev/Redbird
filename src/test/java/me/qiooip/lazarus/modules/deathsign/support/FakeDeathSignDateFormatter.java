package me.qiooip.lazarus.modules.deathsign.support;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignDateFormatter;

import java.util.ArrayList;
import java.util.List;

public final class FakeDeathSignDateFormatter implements DeathSignDateFormatter {

    public String prefix = "D";
    public final List<Long> timestamps = new ArrayList<>();

    @Override
    public String format(long timestamp) {
        this.timestamps.add(timestamp);
        return this.prefix + timestamp;
    }
}
