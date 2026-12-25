package me.qiooip.lazarus.modules.potionlimiter.support;

import me.qiooip.lazarus.modules.potionlimiter.api.PotionLimiterMessages;

public final class FakePotionLimiterMessages implements PotionLimiterMessages {

    public String denyMessage = "PDENY";

    @Override
    public String denyMessage() {
        return this.denyMessage;
    }
}
