package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.mapkit.api.MapkitSettings;

public final class LegacyMapkitSettings implements MapkitSettings {

    @Override
    public String inventoryName() {
        return Config.MAPKIT_INVENTORY_NAME;
    }

    @Override
    public int inventorySize() {
        return Config.MAPKIT_INVENTORY_SIZE;
    }
}
