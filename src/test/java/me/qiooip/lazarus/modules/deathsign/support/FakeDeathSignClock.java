package me.qiooip.lazarus.modules.deathsign.support;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignClock;

import java.util.ArrayList;
import java.util.List;

public final class FakeDeathSignClock implements DeathSignClock {

    public long time = 1000L;
    public boolean increment;
    public final List<Long> calls = new ArrayList<>();

    @Override
    public long now() {
        long value = this.time;
        this.calls.add(value);
        if(this.increment) {
            this.time++;
        }
        return value;
    }
}
