package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.topcommands.api.TopCommandsClock;

public final class LegacyTopCommandsClock implements TopCommandsClock {

    @Override
    public long currentTimeMillis() {
        return System.currentTimeMillis();
    }
}
