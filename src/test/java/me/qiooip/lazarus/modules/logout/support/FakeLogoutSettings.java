package me.qiooip.lazarus.modules.logout.support;

import me.qiooip.lazarus.modules.logout.api.LogoutSettings;

public final class FakeLogoutSettings implements LogoutSettings {

    public int delay = 30;

    public FakeLogoutSettings delay(int delay) {
        this.delay = delay;
        return this;
    }

    @Override
    public int delay() {
        return this.delay;
    }
}
