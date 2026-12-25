package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksFormatter;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;

public final class LegacyDisabledBlocksFormatter implements DisabledBlocksFormatter {

    @Override
    public String materialName(Material material) {
        return ItemUtils.getMaterialName(material);
    }
}
