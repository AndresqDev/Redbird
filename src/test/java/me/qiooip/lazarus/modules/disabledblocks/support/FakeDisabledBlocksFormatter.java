package me.qiooip.lazarus.modules.disabledblocks.support;

import me.qiooip.lazarus.modules.disabledblocks.api.DisabledBlocksFormatter;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class FakeDisabledBlocksFormatter implements DisabledBlocksFormatter {

    public final Map<Material, String> names = new EnumMap<>(Material.class);
    public final List<Material> formatted = new ArrayList<>();

    @Override
    public String materialName(Material material) {
        this.formatted.add(material);
        String value = this.names.get(material);
        return value != null ? value : material.name();
    }
}
