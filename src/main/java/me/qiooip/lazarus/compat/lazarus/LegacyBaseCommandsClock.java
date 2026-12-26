package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.basecommands.api.BaseCommandsClock;

public final class LegacyBaseCommandsClock implements BaseCommandsClock {

    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
