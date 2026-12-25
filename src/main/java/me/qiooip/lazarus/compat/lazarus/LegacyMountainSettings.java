package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.mountain.api.MountainSettings;

public final class LegacyMountainSettings implements MountainSettings {

    @Override
    public int respawnIntervalSeconds() {
        return Config.MOUNTAIN_RESPAWN_INTERVAL;
    }

    @Override
    public int messageIntervalSeconds() {
        return Config.MOUNTAIN_MESSAGE_INTERVAL;
    }
}
