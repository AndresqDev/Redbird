package me.qiooip.lazarus.modules.restore.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class MutableClock extends Clock {

    private long millis;

    private MutableClock(long millis) {
        this.millis = millis;
    }

    public static MutableClock fixed(long millis) {
        return new MutableClock(millis);
    }

    public void setMillis(long millis) {
        this.millis = millis;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return Instant.ofEpochMilli(this.millis);
    }

    @Override
    public long millis() {
        return this.millis;
    }
}
