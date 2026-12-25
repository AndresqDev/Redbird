package me.qiooip.lazarus.modules.potionlimiter.support;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimit;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimits;

import java.util.ArrayList;
import java.util.List;

public final class FakePotionLimits implements PotionLimits {

    public final List<PotionLimit> limits = new ArrayList<>();
    public int loadCalls;

    @Override
    public List<PotionLimit> load() {
        this.loadCalls++;
        return new ArrayList<>(this.limits);
    }
}
