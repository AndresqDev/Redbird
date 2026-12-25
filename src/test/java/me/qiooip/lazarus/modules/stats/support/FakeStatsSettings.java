package me.qiooip.lazarus.modules.stats.support;

import me.qiooip.lazarus.modules.stats.api.StatsItemTemplate;
import me.qiooip.lazarus.modules.stats.api.StatsSettings;

import java.util.ArrayList;
import java.util.List;

public final class FakeStatsSettings implements StatsSettings {

    public String inventoryName = "&cStats &7- &6<player>";
    public int inventorySize = 45;
    public List<StatsItemTemplate> itemTemplates = new ArrayList<>();
    public RuntimeException templatesFailure;

    @Override
    public String inventoryName() {
        return this.inventoryName;
    }

    @Override
    public int inventorySize() {
        return this.inventorySize;
    }

    @Override
    public List<StatsItemTemplate> itemTemplates() {
        if(this.templatesFailure != null) {
            throw this.templatesFailure;
        }
        return this.itemTemplates;
    }
}
