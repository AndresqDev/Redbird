package me.qiooip.lazarus.modules.mountain.support;

import me.qiooip.lazarus.modules.mountain.api.MountainSettings;

public final class FakeMountainSettings implements MountainSettings {

    public int respawnIntervalSeconds = 1800;
    public int messageIntervalSeconds = 300;

    @Override
    public int respawnIntervalSeconds() {
        return this.respawnIntervalSeconds;
    }

    @Override
    public int messageIntervalSeconds() {
        return this.messageIntervalSeconds;
    }
}
