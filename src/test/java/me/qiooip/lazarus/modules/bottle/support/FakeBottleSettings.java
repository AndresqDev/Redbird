package me.qiooip.lazarus.modules.bottle.support;

import me.qiooip.lazarus.modules.bottle.api.BottleSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeBottleSettings implements BottleSettings {

    public String name = "Bottle";
    public List<String> lore = new ArrayList<>(Arrays.asList("Contains: <exp> levels", "Right click <exp>"));
    public boolean dropOnDeath = true;

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public List<String> lore() {
        return this.lore;
    }

    @Override
    public boolean dropOnDeath() {
        return this.dropOnDeath;
    }
}
