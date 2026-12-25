package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverClock;

public final class LegacyCobwebRemoverClock implements CobwebRemoverClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
