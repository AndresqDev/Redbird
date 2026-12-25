package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.salvage.api.SalvageRandom;

import java.util.concurrent.ThreadLocalRandom;

public final class LegacySalvageRandom implements SalvageRandom {

    @Override
    public int nextInt(int bound) {
        return ThreadLocalRandom.current().nextInt(bound);
    }
}
