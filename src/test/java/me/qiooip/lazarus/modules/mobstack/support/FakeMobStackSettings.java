package me.qiooip.lazarus.modules.mobstack.support;

import me.qiooip.lazarus.modules.mobstack.api.MobStackSettings;

import java.util.ArrayList;
import java.util.List;

public final class FakeMobStackSettings implements MobStackSettings {

    public boolean enabled = true;
    public String colorName = "RED";
    public int radius = 15;
    public final List<String> entities = new ArrayList<>();
    public int maxAmount = 200;

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public String colorName() {
        return this.colorName;
    }

    @Override
    public int radius() {
        return this.radius;
    }

    @Override
    public List<String> entities() {
        return this.entities;
    }

    @Override
    public int maxAmount() {
        return this.maxAmount;
    }
}
