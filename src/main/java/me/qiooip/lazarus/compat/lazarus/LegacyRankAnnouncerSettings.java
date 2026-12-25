package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerSettings;

public final class LegacyRankAnnouncerSettings implements RankAnnouncerSettings {

    @Override
    public boolean enabled() {
        return Config.ONLINE_RANK_ANNOUNCER_ENABLED;
    }

    @Override
    public int intervalSeconds() {
        return Config.ONLINE_RANK_ANNOUNCER_INTERVAL;
    }
}
