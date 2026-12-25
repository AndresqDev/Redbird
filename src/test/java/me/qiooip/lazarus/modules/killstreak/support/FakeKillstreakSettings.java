package me.qiooip.lazarus.modules.killstreak.support;

import me.qiooip.lazarus.modules.killstreak.api.KillstreakSettings;

public final class FakeKillstreakSettings implements KillstreakSettings {

    public boolean kitmap = true;
    public boolean enabled = true;

    @Override
    public boolean kitmapEnabled() {
        return this.kitmap;
    }

    @Override
    public boolean killstreakEnabled() {
        return this.enabled;
    }
}
