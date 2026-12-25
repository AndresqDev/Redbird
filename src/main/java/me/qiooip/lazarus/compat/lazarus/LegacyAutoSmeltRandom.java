package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltRandom;

import java.util.concurrent.ThreadLocalRandom;

public final class LegacyAutoSmeltRandom implements AutoSmeltRandom {

    @Override
    public int nextInt(int least, int bound) {
        return ThreadLocalRandom.current().nextInt(least, bound);
    }
}
