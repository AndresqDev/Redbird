package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClock;

public final class FakePvpProtClock implements PvpProtClock {

    public long time;
    public int calls;

    @Override
    public long currentTimeMillis() {
        this.calls++;
        return this.time;
    }
}
