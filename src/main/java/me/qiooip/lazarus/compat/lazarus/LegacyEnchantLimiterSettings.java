package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterSettings;

public final class LegacyEnchantLimiterSettings implements EnchantLimiterSettings {

    @Override
    public String unrepairableLore() {
        return Config.UNREPAIRABLE_ITEM_LORE;
    }
}
