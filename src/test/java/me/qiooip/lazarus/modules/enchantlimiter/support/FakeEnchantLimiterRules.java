package me.qiooip.lazarus.modules.enchantlimiter.support;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRule;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterRules;

import java.util.ArrayList;
import java.util.List;

public final class FakeEnchantLimiterRules implements EnchantLimiterRules {

    public final List<EnchantLimiterRule> rules = new ArrayList<>();
    public int loadCalls;

    @Override
    public List<EnchantLimiterRule> load() {
        this.loadCalls++;
        return new ArrayList<>(this.rules);
    }
}
