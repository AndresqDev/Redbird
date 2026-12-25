package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.dragon.api.DragonSettings;

public final class LegacyDragonSettings implements DragonSettings {

    @Override
    public String name() {
        return Config.ENDER_DRAGON_NAME;
    }

    @Override
    public int health() {
        return Config.ENDER_DRAGON_HEALTH;
    }
}
