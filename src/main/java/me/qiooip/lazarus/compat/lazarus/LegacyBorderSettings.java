package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.border.api.BorderSettings;
import org.bukkit.World;

public final class LegacyBorderSettings implements BorderSettings {

    @Override
    public int borderSize(World.Environment environment) {
        return Config.BORDER_SIZE.get(environment);
    }
}
