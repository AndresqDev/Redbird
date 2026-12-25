package me.qiooip.lazarus.modules.restore.support;

import me.qiooip.lazarus.modules.restore.api.RestoreSettings;

public final class FakeRestoreSettings implements RestoreSettings {

    public boolean enabled = true;
    public int fileCacheHours = 48;

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public int fileCacheHours() {
        return this.fileCacheHours;
    }
}
