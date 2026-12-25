package me.qiooip.lazarus.modules.rankannouncer.support;

import me.qiooip.lazarus.modules.rankannouncer.api.RankAnnouncerSettings;

public final class FakeRankAnnouncerSettings implements RankAnnouncerSettings {

    public boolean enabled = true;
    public int intervalSeconds = 600;

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public int intervalSeconds() {
        return this.intervalSeconds;
    }
}
