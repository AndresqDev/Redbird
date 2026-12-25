package me.qiooip.lazarus.modules.endportal.support;

import me.qiooip.lazarus.modules.endportal.api.EndPortalMessage;
import me.qiooip.lazarus.modules.endportal.api.EndPortalMessages;

public final class FakeEndPortalMessages implements EndPortalMessages {

    @Override
    public String prefix() {
        return "P";
    }

    @Override
    public String message(EndPortalMessage message) {
        return message.name();
    }
}
