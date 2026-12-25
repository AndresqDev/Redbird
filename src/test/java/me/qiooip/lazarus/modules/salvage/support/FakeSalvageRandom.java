package me.qiooip.lazarus.modules.salvage.support;

import me.qiooip.lazarus.modules.salvage.api.SalvageRandom;

public final class FakeSalvageRandom implements SalvageRandom {

    public int value;
    public int bound = -1;
    public int calls;

    @Override
    public int nextInt(int bound) {
        this.calls++;
        this.bound = bound;
        return this.value;
    }
}
