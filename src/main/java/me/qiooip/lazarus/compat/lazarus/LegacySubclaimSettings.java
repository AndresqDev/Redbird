package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.subclaim.api.SubclaimSettings;

public final class LegacySubclaimSettings implements SubclaimSettings {

    @Override
    public String signTitle() {
        return Config.SUBCLAIMS_SIGN_TITLE;
    }

    @Override
    public String leaderOnly() {
        return Config.SUBCLAIMS_LEADER_ONLY;
    }

    @Override
    public String coLeadersOnly() {
        return Config.SUBCLAIMS_CO_LEADERS_ONLY;
    }

    @Override
    public String captainsOnly() {
        return Config.SUBCLAIMS_CAPTAINS_ONLY;
    }
}
