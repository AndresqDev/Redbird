package me.qiooip.lazarus.modules.cobwebremover.support;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverClock;

public final class FakeCobwebRemoverClock implements CobwebRemoverClock {

    public long now;
    public int calls;

    @Override
    public long currentTimeMillis() {
        this.calls++;
        return this.now;
    }
}
