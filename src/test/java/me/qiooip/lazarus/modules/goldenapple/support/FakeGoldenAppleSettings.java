package me.qiooip.lazarus.modules.goldenapple.support;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleSettings;

public final class FakeGoldenAppleSettings implements GoldenAppleSettings {

    public int normalCooldown = 120;
    public int enchantedCooldown = 7200;
    public int normalCalls;
    public int enchantedCalls;

    @Override
    public int normalCooldownSeconds() {
        this.normalCalls++;
        return this.normalCooldown;
    }

    @Override
    public int enchantedCooldownSeconds() {
        this.enchantedCalls++;
        return this.enchantedCooldown;
    }
}
