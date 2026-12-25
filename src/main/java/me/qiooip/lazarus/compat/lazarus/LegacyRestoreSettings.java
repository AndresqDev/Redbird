package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.restore.api.RestoreSettings;

public final class LegacyRestoreSettings implements RestoreSettings {

    @Override
    public boolean enabled() {
        return Config.INVENTORY_RESTORE_ENABLED;
    }

    @Override
    public int fileCacheHours() {
        return Config.INVENTORY_RESTORE_FILE_CACHE;
    }
}
