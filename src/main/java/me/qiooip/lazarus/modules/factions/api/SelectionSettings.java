package me.qiooip.lazarus.modules.factions.api;

import java.util.List;

public interface SelectionSettings {

    String wandMaterial(String type);

    String wandName(String type);

    List<String> wandLore(String type);
}
