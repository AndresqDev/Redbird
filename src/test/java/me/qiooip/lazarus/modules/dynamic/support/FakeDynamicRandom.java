package me.qiooip.lazarus.modules.dynamic.support;

import me.qiooip.lazarus.modules.dynamic.api.DynamicRandom;

import java.util.ArrayDeque;
import java.util.Deque;

public final class FakeDynamicRandom implements DynamicRandom {

    public int value;
    public final Deque<Integer> values = new ArrayDeque<>();
    public Integer lastBound;
    public int calls;

    @Override
    public int nextInt(int bound) {
        this.calls++;
        this.lastBound = bound;
        return this.values.isEmpty() ? this.value : this.values.removeFirst();
    }
}
