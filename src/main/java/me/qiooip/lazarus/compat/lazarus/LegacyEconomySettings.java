package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.economy.api.EconomySettings;

public final class LegacyEconomySettings implements EconomySettings {

    @Override
    public int maxBalance() {
        return Config.MAX_BALANCE;
    }
}
