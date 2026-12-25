package me.qiooip.lazarus.modules.filter.support;

import me.qiooip.lazarus.modules.filter.api.FilterFormatter;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public final class FakeFilterFormatter implements FilterFormatter {

    public Material parseResult;
    public final List<String> parsed = new ArrayList<>();
    public final List<String> joins = new ArrayList<>();

    @Override
    public Material parseMaterial(String value) {
        this.parsed.add(value);
        return this.parseResult;
    }

    @Override
    public String materialName(Material material) {
        return material.name().toLowerCase();
    }

    @Override
    public String capitalize(String value) {
        return String.valueOf(value.charAt(0)).toUpperCase() + value.substring(1);
    }

    @Override
    public String joinList(List<String> values, String delimiter, int start) {
        if(values.size() < start) return "";
        String joined = String.join(delimiter, values.subList(start - 1, values.size()));
        this.joins.add(joined);
        return joined;
    }
}
