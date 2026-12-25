package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.leaderboard.api.LeaderboardSettings;

public final class LegacyLeaderboardSettings implements LeaderboardSettings {

    @Override
    public boolean kitmapModeEnabled() {
        return Config.KITMAP_MODE_ENABLED;
    }
}
