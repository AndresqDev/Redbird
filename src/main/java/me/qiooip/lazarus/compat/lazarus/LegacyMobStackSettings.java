package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.mobstack.api.MobStackSettings;

import java.util.List;

public final class LegacyMobStackSettings implements MobStackSettings {

    @Override
    public boolean enabled() {
        return Config.MOB_STACK_ENABLED;
    }

    @Override
    public String colorName() {
        return Config.MOB_STACK_COLOR;
    }

    @Override
    public int radius() {
        return Config.MOB_STACK_RADIUS;
    }

    @Override
    public List<String> entities() {
        return Config.MOB_STACK_ENTITIES;
    }

    @Override
    public int maxAmount() {
        return Config.MOB_STACK_MAX_AMOUNT;
    }
}
