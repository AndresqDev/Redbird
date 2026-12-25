package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.cobwebremover.api.CobwebRemoverSettings;

public final class LegacyCobwebRemoverSettings implements CobwebRemoverSettings {

    @Override
    public boolean enabled() {
        return Config.COBWEB_REMOVER_ENABLED;
    }

    @Override
    public int removeAfterSeconds() {
        return Config.COBWEB_REMOVER_REMOVE_AFTER;
    }
}
