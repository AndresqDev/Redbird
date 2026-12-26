package me.qiooip.lazarus.modules.enchantlimiter.support;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterMessages;

public final class FakeEnchantLimiterMessages implements EnchantLimiterMessages {

    public String prefix = "P";
    public String unrepairable = "UNREPAIRABLE";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String unrepairableItemMessage() {
        return this.unrepairable;
    }
}
