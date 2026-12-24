package me.qiooip.lazarus.modules.economy.support;

import me.qiooip.lazarus.modules.economy.api.SignShopSettings;

import java.util.Arrays;
import java.util.List;

public final class FakeSignShopSettings implements SignShopSettings {

    private List<String> buySignLines = Arrays.asList("&a[Buy]", "<material>", "<amount>", "$<price>");
    private List<String> sellSignLines = Arrays.asList("&c[Sell]", "<material>", "<amount>", "$<price>");

    public FakeSignShopSettings() {
    }

    public FakeSignShopSettings(List<String> buySignLines, List<String> sellSignLines) {
        this.buySignLines = buySignLines;
        this.sellSignLines = sellSignLines;
    }

    public void buySignLines(List<String> buySignLines) {
        this.buySignLines = buySignLines;
    }

    public void sellSignLines(List<String> sellSignLines) {
        this.sellSignLines = sellSignLines;
    }

    @Override
    public List<String> buySignLines() {
        return this.buySignLines;
    }

    @Override
    public List<String> sellSignLines() {
        return this.sellSignLines;
    }
}
