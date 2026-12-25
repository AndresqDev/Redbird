package me.qiooip.lazarus.modules.kitmap.support;

import me.qiooip.lazarus.modules.kitmap.api.KitmapMessages;

public final class FakeKitmapMessages implements KitmapMessages {

    public String denyDropMessage = "PDENY";

    @Override
    public String denyDropMessage() {
        return this.denyDropMessage;
    }
}
