package me.qiooip.lazarus.modules.stats.api;

import java.util.List;

public interface StatsSettings {

    String inventoryName();

    int inventorySize();

    List<StatsItemTemplate> itemTemplates();
}
