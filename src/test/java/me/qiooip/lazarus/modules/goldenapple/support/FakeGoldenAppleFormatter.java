package me.qiooip.lazarus.modules.goldenapple.support;

import me.qiooip.lazarus.modules.goldenapple.api.GoldenAppleFormatter;

public final class FakeGoldenAppleFormatter implements GoldenAppleFormatter {

    public String normalPrefix = "N:";
    public String enchantedPrefix = "E:";

    @Override
    public String normalTime(int seconds) {
        return this.normalPrefix + seconds;
    }

    @Override
    public String enchantedTime(int seconds) {
        return this.enchantedPrefix + seconds;
    }
}
