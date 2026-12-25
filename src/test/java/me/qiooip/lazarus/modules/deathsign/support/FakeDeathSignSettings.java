package me.qiooip.lazarus.modules.deathsign.support;

import me.qiooip.lazarus.modules.deathsign.api.DeathSignSettings;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class FakeDeathSignSettings implements DeathSignSettings {

    public boolean enabled = true;
    public String name = "§6DeathSign";
    public List<String> lore = new ArrayList<>(Arrays.asList("<killer>", "killed", "<victim>", "<date>"));

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public List<String> lore() {
        return this.lore;
    }
}
