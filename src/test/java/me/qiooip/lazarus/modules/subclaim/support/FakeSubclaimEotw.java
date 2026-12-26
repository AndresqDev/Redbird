package me.qiooip.lazarus.modules.subclaim.support;

import me.qiooip.lazarus.modules.subclaim.api.SubclaimEotw;

public final class FakeSubclaimEotw implements SubclaimEotw {

    public boolean active;

    @Override
    public boolean isActive() {
        return this.active;
    }
}
