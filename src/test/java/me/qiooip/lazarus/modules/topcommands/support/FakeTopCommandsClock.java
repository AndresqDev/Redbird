package me.qiooip.lazarus.modules.topcommands.support;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsClock;

public final class FakeTopCommandsClock implements TopCommandsClock {

    public long now;
    public int calls;

    @Override
    public long currentTimeMillis() {
        this.calls++;
        return this.now;
    }
}
