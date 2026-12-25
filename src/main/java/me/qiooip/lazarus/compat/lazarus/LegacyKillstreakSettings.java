package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.killstreak.api.KillstreakSettings;

public final class LegacyKillstreakSettings implements KillstreakSettings {

    @Override
    public boolean kitmapEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }

    @Override
    public boolean killstreakEnabled() {
        return Config.KITMAP_KILLSTREAK_ENABLED;
    }
}
