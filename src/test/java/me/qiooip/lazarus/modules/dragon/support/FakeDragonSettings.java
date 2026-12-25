package me.qiooip.lazarus.modules.dragon.support;

import me.qiooip.lazarus.modules.dragon.api.DragonSettings;

public final class FakeDragonSettings implements DragonSettings {

    public String name = "DragonName";
    public int health = 600;

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public int health() {
        return this.health;
    }
}
