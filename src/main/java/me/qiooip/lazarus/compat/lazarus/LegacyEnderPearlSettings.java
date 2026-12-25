package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlSettings;

public final class LegacyEnderPearlSettings implements EnderPearlSettings {

    @Override
    public boolean cooldownEnabled() {
        return Config.ENDER_PEARL_COOLDOWN_ENABLED;
    }

    @Override
    public int cooldownTime() {
        return Config.ENDER_PEARL_COOLDOWN_TIME;
    }

    @Override
    public boolean refundOnCancel() {
        return Config.ENDER_PEARL_REFUND_ENDER_PEARL_ON_CANCEL;
    }
}
