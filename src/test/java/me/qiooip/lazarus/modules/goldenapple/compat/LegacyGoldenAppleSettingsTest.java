package me.qiooip.lazarus.modules.goldenapple.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyGoldenAppleSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyGoldenAppleSettingsTest {

    @Test
    void cooldownsReadLiveConfigFields() {
        int oldNormal = Config.NORMAL_GOLDEN_APPLE_COOLDOWN;
        int oldEnchanted = Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN;
        try {
            Config.NORMAL_GOLDEN_APPLE_COOLDOWN = 12;
            Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN = 34;
            LegacyGoldenAppleSettings settings = new LegacyGoldenAppleSettings();
            assertEquals(12, settings.normalCooldownSeconds());
            assertEquals(34, settings.enchantedCooldownSeconds());
            Config.NORMAL_GOLDEN_APPLE_COOLDOWN = 56;
            Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN = 78;
            assertEquals(56, settings.normalCooldownSeconds());
            assertEquals(78, settings.enchantedCooldownSeconds());
        } finally {
            Config.NORMAL_GOLDEN_APPLE_COOLDOWN = oldNormal;
            Config.ENCHANTED_GOLDEN_APPLE_COOLDOWN = oldEnchanted;
        }
    }
}
