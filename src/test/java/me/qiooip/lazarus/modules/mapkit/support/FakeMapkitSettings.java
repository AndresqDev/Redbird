package me.qiooip.lazarus.modules.mapkit.support;

import me.qiooip.lazarus.modules.mapkit.api.MapkitSettings;

public final class FakeMapkitSettings implements MapkitSettings {

    public String inventoryName = "§4§lMapKit";
    public int inventorySize = 54;
    public int nameCalls;
    public int sizeCalls;

    @Override
    public String inventoryName() {
        this.nameCalls++;
        return this.inventoryName;
    }

    @Override
    public int inventorySize() {
        this.sizeCalls++;
        return this.inventorySize;
    }
}
