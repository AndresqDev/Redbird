package me.qiooip.lazarus.modules.expamplifier.compat;

import me.qiooip.lazarus.compat.lazarus.LegacyExpAmplifierSettings;
import me.qiooip.lazarus.config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyExpAmplifierSettingsTest {

    @Test
    void multipliersReadLiveConfigFields() {
        int oldLooting = Config.EXP_AMPLIFIER_LOOTING;
        int oldFortune = Config.EXP_AMPLIFIER_FORTUNE;
        try {
            Config.EXP_AMPLIFIER_LOOTING = 4;
            Config.EXP_AMPLIFIER_FORTUNE = 5;
            LegacyExpAmplifierSettings settings = new LegacyExpAmplifierSettings();
            assertEquals(4, settings.lootingMultiplier());
            assertEquals(5, settings.fortuneMultiplier());
            Config.EXP_AMPLIFIER_LOOTING = 9;
            Config.EXP_AMPLIFIER_FORTUNE = 11;
            assertEquals(9, settings.lootingMultiplier());
            assertEquals(11, settings.fortuneMultiplier());
        } finally {
            Config.EXP_AMPLIFIER_LOOTING = oldLooting;
            Config.EXP_AMPLIFIER_FORTUNE = oldFortune;
        }
    }
}
