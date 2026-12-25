package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.stattrak.api.StattrakClock;

public final class LegacyStattrakClock implements StattrakClock {

    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
