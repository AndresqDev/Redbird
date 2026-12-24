package me.qiooip.lazarus.modules.loot.support;

import me.qiooip.lazarus.modules.loot.api.LootSettings;

public final class FakeLootSettings implements LootSettings {

    public int inventorySize = 9;
    public String inventoryName = "&3&l<event>'s &4&lloot";
    public int defaultRewardAmount = 1;

    @Override
    public int inventorySize() {
        return this.inventorySize;
    }

    @Override
    public String inventoryName() {
        return this.inventoryName;
    }

    @Override
    public int defaultRewardAmount() {
        return this.defaultRewardAmount;
    }
}
