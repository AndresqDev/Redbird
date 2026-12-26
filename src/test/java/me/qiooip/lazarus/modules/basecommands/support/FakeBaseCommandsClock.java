package me.qiooip.lazarus.modules.basecommands.support;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsClock;

public final class FakeBaseCommandsClock implements BaseCommandsClock {

    public long now;

    @Override
    public long now() {
        return this.now;
    }
}
