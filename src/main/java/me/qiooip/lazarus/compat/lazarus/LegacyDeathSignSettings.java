package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.deathsign.api.DeathSignSettings;

import java.util.List;

public final class LegacyDeathSignSettings implements DeathSignSettings {

    @Override
    public boolean enabled() {
        return Config.DEATH_SIGN_ENABLED;
    }

    @Override
    public String name() {
        return Config.DEATH_SIGN_NAME;
    }

    @Override
    public List<String> lore() {
        return Config.DEATH_SIGN_LORE;
    }
}
