package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleSettings;

public final class LegacyGoldenAppleSettings implements GoldenAppleSettings {

    @Override
    public int normalCooldownSeconds() {
        return Config.NORMAL_GOLDEN_APPLE_COOLDOWN;
    }

    @Override
    public int enchantedCooldownSeconds() {
        return Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN;
    }
}
