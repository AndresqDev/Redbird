package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.factions.api.GlassSettings;

public final class LegacyGlassSettings implements GlassSettings {

    @Override
    public boolean canEnterOwnClaim() {
        return Config.PVP_PROTECTION_CAN_ENTER_OWN_CLAIM;
    }
}
