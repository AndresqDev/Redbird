package me.qiooip.lazarus.modules.lunarclient.support;

import me.qiooip.lazarus.modules.lunarclient.api.LunarItems;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeLunarItems implements LunarItems {

    public final Map<String, Material> materials = new HashMap<>();
    public final List<String> parsed = new ArrayList<>();

    @Override
    public Material parseMaterial(String value) {
        this.parsed.add(value);
        return this.materials.get(value);
    }
}
