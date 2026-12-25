package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.eotw.api.EotwSettings;

public final class LegacyEotwSettings implements EotwSettings {

    @Override
    public boolean clearDeathbansOnStart() {
        return Config.EOTW_CLEAR_DEATHBANS_ON_START;
    }

    @Override
    public double factionMinDtr() {
        return Config.FACTION_MIN_DTR;
    }
}
