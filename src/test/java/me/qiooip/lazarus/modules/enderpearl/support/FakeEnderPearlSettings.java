package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlSettings;

public final class FakeEnderPearlSettings implements EnderPearlSettings {

    public boolean cooldownEnabled = true;
    public int cooldownTime = 20;
    public boolean refundOnCancel = true;

    @Override
    public boolean cooldownEnabled() {
        return this.cooldownEnabled;
    }

    @Override
    public int cooldownTime() {
        return this.cooldownTime;
    }

    @Override
    public boolean refundOnCancel() {
        return this.refundOnCancel;
    }
}
