package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.loot.api.LootSettings;

public final class LegacyLootSettings implements LootSettings {

    @Override
    public int inventorySize() {
        return Config.LOOT_INVENTORY_SIZE;
    }

    @Override
    public String inventoryName() {
        return Config.LOOT_INVENTORY_NAME;
    }

    @Override
    public int defaultRewardAmount() {
        return Config.LOOT_DEFAULT_REWARD_AMOUNT;
    }
}
