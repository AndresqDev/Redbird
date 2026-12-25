package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksSettings;
import org.bukkit.Material;

public final class LegacyDisabledBlocksSettings implements DisabledBlocksSettings {

    @Override
    public boolean isDisabled(Material material) {
        return Config.DISABLED_BLOCK_PLACEMENT.contains(material);
    }
}
