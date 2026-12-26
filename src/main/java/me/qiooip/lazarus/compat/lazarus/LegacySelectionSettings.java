package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.Lazarus;
import me.qiooip.lazarus.modules.factions.api.SelectionSettings;

import java.util.List;

public final class LegacySelectionSettings implements SelectionSettings {

    @Override
    public String wandMaterial(String type) {
        return Lazarus.getInstance().getConfig().getString(type + "_WAND.MATERIAL_ID");
    }

    @Override
    public String wandName(String type) {
        return Lazarus.getInstance().getConfig().getString(type + "_WAND.NAME");
    }

    @Override
    public List<String> wandLore(String type) {
        return Lazarus.getInstance().getConfig().getStringList(type + "_WAND.LORE");
    }
}
