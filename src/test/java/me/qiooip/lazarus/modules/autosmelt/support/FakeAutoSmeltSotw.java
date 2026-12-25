package me.qiooip.lazarus.modules.autosmelt.support;

import me.qiooip.lazarus.modules.autosmelt.api.AutoSmeltSotw;

public final class FakeAutoSmeltSotw implements AutoSmeltSotw {

    public boolean active;
    public int calls;

    @Override
    public boolean isActive() {
        this.calls++;
        return this.active;
    }
}
