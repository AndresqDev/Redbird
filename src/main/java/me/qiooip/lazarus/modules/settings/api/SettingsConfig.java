package me.qiooip.lazarus.modules.settings.api;

import java.util.List;

public interface SettingsConfig {

    String inventoryName();

    int inventorySize();

    List<SettingsEntry> loadEntries();
}
