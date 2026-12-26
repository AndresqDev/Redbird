package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpClock;

public final class LegacyPvpClock implements PvpClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
