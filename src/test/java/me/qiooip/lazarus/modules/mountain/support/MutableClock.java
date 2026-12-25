package me.qiooip.lazarus.modules.mountain.support;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class MutableClock extends Clock {

    private long millis;
    private final ZoneId zone;

    public MutableClock(long millis, ZoneId zone) {
        this.millis = millis;
        this.zone = zone;
    }

    public void setMillis(long millis) {
        this.millis = millis;
    }

    public void advance(long millis) {
        this.millis += millis;
    }

    @Override
    public ZoneId getZone() {
        return this.zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new MutableClock(this.millis, zone);
    }

    @Override
    public Instant instant() {
        return Instant.ofEpochMilli(this.millis);
    }

    @Override
    public long millis() {
        return this.millis;
    }

    public static MutableClock fixed(long millis) {
        return new MutableClock(millis, ZoneOffset.UTC);
    }
}
