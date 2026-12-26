package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtClock;

public final class LegacyPvpProtClock implements PvpProtClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
