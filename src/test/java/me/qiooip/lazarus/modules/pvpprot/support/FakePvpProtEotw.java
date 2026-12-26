package me.qiooip.lazarus.modules.pvpprot.support;

import me.qiooip.lazarus.modules.pvpprot.api.PvpProtEotw;

public final class FakePvpProtEotw implements PvpProtEotw {

    public boolean active;
    public int calls;

    @Override
    public boolean isActive() {
        this.calls++;
        return this.active;
    }
}
