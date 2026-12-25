package me.qiooip.lazarus.modules.leaderboard.support;

import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardSettings;

public final class FakeLeaderboardSettings implements LeaderboardSettings {

    public boolean kitmapModeEnabled;

    @Override
    public boolean kitmapModeEnabled() {
        return this.kitmapModeEnabled;
    }
}
