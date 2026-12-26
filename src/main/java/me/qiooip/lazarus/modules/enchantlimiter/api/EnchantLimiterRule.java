package me.qiooip.lazarus.modules.enchantlimiter.api;

public final class EnchantLimiterRule {

    private final String enchantmentName;
    private final int level;

    public EnchantLimiterRule(String enchantmentName, int level) {
        this.enchantmentName = enchantmentName;
        this.level = level;
    }

    public String enchantmentName() {
        return this.enchantmentName;
    }

    public int level() {
        return this.level;
    }
}
