package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.pvp.api.PvpRandom;

import java.util.concurrent.ThreadLocalRandom;

public final class LegacyPvpRandom implements PvpRandom {

    @Override
    public int nextInt() {
        return ThreadLocalRandom.current().nextInt();
    }
}
