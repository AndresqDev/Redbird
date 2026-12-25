package me.qiooip.lazarus.modules.foundore.support;

import me.qiooip.lazarus.modules.foundore.api.FoundOreMessages;

public final class FakeFoundOreMessages implements FoundOreMessages {

    public String message = "FOUND <player> <amount>";

    @Override
    public String message() {
        return this.message;
    }
}
