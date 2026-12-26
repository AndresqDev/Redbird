package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.dynamic.api.DynamicRandom;

import java.util.concurrent.ThreadLocalRandom;

public final class LegacyDynamicRandom implements DynamicRandom {

    @Override
    public int nextInt(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }
}
