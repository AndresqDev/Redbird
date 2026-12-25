package me.qiooip.lazarus.modules.stattrak.support;

import me.qiooip.lazarus.modules.stattrak.api.StattrakClock;

public final class FakeStattrakClock implements StattrakClock {

    public long time = 1234L;
    public int calls;

    @Override
    public long now() {
        this.calls++;
        return this.time;
    }
}
