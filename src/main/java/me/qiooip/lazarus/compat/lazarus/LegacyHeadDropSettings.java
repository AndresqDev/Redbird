package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.headdrop.api.HeadDropSettings;

public final class LegacyHeadDropSettings implements HeadDropSettings {

    @Override
    public boolean enabled() {
        return Config.HEAD_DROP_ENABLED;
    }

    @Override
    public String nameFormat() {
        return Config.HEAD_DROP_NAME_FORMAT;
    }
}
