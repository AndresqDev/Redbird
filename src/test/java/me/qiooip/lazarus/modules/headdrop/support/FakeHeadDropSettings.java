package me.qiooip.lazarus.modules.headdrop.support;

import me.qiooip.lazarus.modules.headdrop.api.HeadDropSettings;

public final class FakeHeadDropSettings implements HeadDropSettings {

    public boolean enabled = true;
    public String nameFormat = "§b<player>'s head";

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public String nameFormat() {
        return this.nameFormat;
    }
}
