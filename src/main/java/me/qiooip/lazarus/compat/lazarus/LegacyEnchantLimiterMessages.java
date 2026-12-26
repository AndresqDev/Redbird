package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.enchantlimiter.api.EnchantLimiterMessages;

public final class LegacyEnchantLimiterMessages implements EnchantLimiterMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String unrepairableItemMessage() {
        return Language.UNREPAIRABLE_ITEM_MESSAGE;
    }
}
