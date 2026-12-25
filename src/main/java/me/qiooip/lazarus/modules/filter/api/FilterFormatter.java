package me.qiooip.lazarus.modules.filter.api;

import org.bukkit.Material;

import java.util.List;

public interface FilterFormatter {

    Material parseMaterial(String value);

    String materialName(Material material);

    String capitalize(String value);

    String joinList(List<String> values, String delimiter, int start);
}
