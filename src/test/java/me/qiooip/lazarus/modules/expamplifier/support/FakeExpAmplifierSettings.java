package me.qiooip.lazarus.modules.expamplifier.support;

import me.qiooip.lazarus.modules.expamplifier.api.ExpAmplifierSettings;

public final class FakeExpAmplifierSettings implements ExpAmplifierSettings {

    public int lootingMultiplier = 3;
    public int fortuneMultiplier = 3;
    public int lootingCalls;
    public int fortuneCalls;

    @Override
    public int lootingMultiplier() {
        this.lootingCalls++;
        return this.lootingMultiplier;
    }

    @Override
    public int fortuneMultiplier() {
        this.fortuneCalls++;
        return this.fortuneMultiplier;
    }
}
