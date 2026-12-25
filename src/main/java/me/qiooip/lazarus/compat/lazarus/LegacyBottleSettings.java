package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.bottle.api.BottleSettings;

import java.util.List;

public final class LegacyBottleSettings implements BottleSettings {

    @Override
    public String name() {
        return Config.BOTTLE_NAME;
    }

    @Override
    public List<String> lore() {
        return Config.BOTTLE_LORE;
    }

    @Override
    public boolean dropOnDeath() {
        return Config.BOTTLE_DROP_ON_DEATH;
    }
}
