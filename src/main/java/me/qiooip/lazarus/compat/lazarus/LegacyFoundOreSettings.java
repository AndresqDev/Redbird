package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.foundore.api.FoundOreSettings;
import me.qiooip.lazarus.utils.item.ItemUtils;

import java.util.List;

public final class LegacyFoundOreSettings implements FoundOreSettings {

    @Override
    public boolean enabled() {
        return Config.FOUND_ORE_ENABLED;
    }

    @Override
    public List<int[]> blockRelatives() {
        return ItemUtils.BLOCK_RELATIVES;
    }
}
