package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltRandom;

public final class FakeAutoSmeltRandom implements AutoSmeltRandom {

    public int value = 4;
    public int least = -1;
    public int bound = -1;
    public int calls;

    @Override
    public int nextInt(int least, int bound) {
        this.calls++;
        this.least = least;
        this.bound = bound;
        return this.value;
    }
}
