package me.qiooip.lazarus.modules.sotw.support;

import me.qiooip.lazarus.modules.sotw.api.SotwTimers;

import java.util.ArrayList;
import java.util.List;

public final class FakeSotwTimers implements SotwTimers {

    public boolean active;
    public final List<Integer> activations = new ArrayList<>();
    public int cancelCalls;
    public String dynamicTimeLeft = "T";
    public int dynamicTimeLeftCalls;

    @Override
    public boolean isActive() {
        return this.active;
    }

    @Override
    public void activate(int seconds) {
        this.activations.add(seconds);
        this.active = true;
    }

    @Override
    public void cancel() {
        this.cancelCalls++;
        this.active = false;
    }

    @Override
    public String dynamicTimeLeft() {
        this.dynamicTimeLeftCalls++;
        return this.dynamicTimeLeft;
    }
}
