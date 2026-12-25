package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignClock;

public final class LegacyDeathSignClock implements DeathSignClock {

    @Override
    public long now() {
        return System.currentTimeMillis();
    }
}
