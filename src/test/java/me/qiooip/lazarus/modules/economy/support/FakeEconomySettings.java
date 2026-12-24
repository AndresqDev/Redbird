package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.EconomySettings;

public final class FakeEconomySettings implements EconomySettings {

    private int maxBalance;
    private int reads;

    public FakeEconomySettings(int maxBalance) {
        this.maxBalance = maxBalance;
    }

    public void maxBalance(int maxBalance) {
        this.maxBalance = maxBalance;
    }

    public int reads() {
        return this.reads;
    }

    @Override
    public int maxBalance() {
        this.reads++;
        return this.maxBalance;
    }
}
