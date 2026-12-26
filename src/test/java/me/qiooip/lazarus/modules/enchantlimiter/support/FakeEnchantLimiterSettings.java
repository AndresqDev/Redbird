package me.qiooip.lazarus.modules.enchantlimiter.support;

import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterSettings;

public final class FakeEnchantLimiterSettings implements EnchantLimiterSettings {

    public String unrepairableLore = "Unrepairable";

    @Override
    public String unrepairableLore() {
        return this.unrepairableLore;
    }
}
