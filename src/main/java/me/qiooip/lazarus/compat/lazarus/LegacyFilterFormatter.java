package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.modules.filter.api.FilterFormatter;
import me.qiooip.lazarus.utils.StringUtils;
import me.qiooip.lazarus.utils.item.ItemUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class LegacyFilterFormatter implements FilterFormatter {

    @Override
    public Material parseMaterial(String value) {
        ItemStack item = ItemUtils.parseItem(value);
        return item == null ? null : item.getType();
    }

    @Override
    public String materialName(Material material) {
        return StringUtils.getMaterialName(material);
    }

    @Override
    public String capitalize(String value) {
        return StringUtils.capitalize(value);
    }

    @Override
    public String joinList(List<String> values, String delimiter, int start) {
        return StringUtils.joinList(values, delimiter, start);
    }
}
