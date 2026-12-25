package me.qiooip.lazarus.modules.enderpearl.support;

import me.qiooip.lazarus.modules.enderpearl.api.EnderPearlMessages;

public final class FakeEnderPearlMessages implements EnderPearlMessages {

    public String prefix = "P";
    public String denyMessage = "DENY";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String denyMessage(String seconds) {
        return this.denyMessage + ":" + seconds;
    }
}
