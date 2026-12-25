package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.expamplifier.api.ExpAmplifierSettings;

public final class LegacyExpAmplifierSettings implements ExpAmplifierSettings {

    @Override
    public int lootingMultiplier() {
        return Config.EXP_AMPLIFIER_LOOTING;
    }

    @Override
    public int fortuneMultiplier() {
        return Config.EXP_AMPLIFIER_FORTUNE;
    }
}
