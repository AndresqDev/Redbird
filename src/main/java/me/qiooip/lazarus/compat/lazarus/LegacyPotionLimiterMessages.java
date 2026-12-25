package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterMessages;

public final class LegacyPotionLimiterMessages implements PotionLimiterMessages {

    @Override
    public String denyMessage() {
        return Language.PREFIX + Language.POTION_LIMITER_DENY_MESSAGE;
    }
}
