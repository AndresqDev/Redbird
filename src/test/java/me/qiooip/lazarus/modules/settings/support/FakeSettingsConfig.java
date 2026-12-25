package me.qiooip.lazarus.modules.settings.support;

import me.qiooip.lazarus.modules.settings.api.SettingsConfig;
import me.qiooip.lazarus.modules.settings.api.SettingsEntry;

import java.util.ArrayList;
import java.util.List;

public final class FakeSettingsConfig implements SettingsConfig {

    public String inventoryName = "Title";
    public int inventorySize = 45;
    public List<SettingsEntry> entries = new ArrayList<>();
    public int loadCalls;

    @Override
    public String inventoryName() {
        return this.inventoryName;
    }

    @Override
    public int inventorySize() {
        return this.inventorySize;
    }

    @Override
    public List<SettingsEntry> loadEntries() {
        this.loadCalls++;
        return this.entries;
    }
}
