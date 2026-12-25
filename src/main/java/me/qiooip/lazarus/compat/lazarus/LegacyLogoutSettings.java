package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.logout.api.LogoutSettings;

public final class LegacyLogoutSettings implements LogoutSettings {

    @Override
    public int delay() {
        return Config.LOGOUT_DELAY;
    }
}
