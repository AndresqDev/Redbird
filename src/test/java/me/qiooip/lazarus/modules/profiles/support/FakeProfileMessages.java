package me.qiooip.lazarus.modules.profiles.support;

import me.qiooip.lazarus.modules.profiles.api.ProfileMessages;

public final class FakeProfileMessages implements ProfileMessages {

    public String message = "USERDATA_FAILED_TO_LOAD";
    public int calls;

    @Override
    public String userdataFailedToLoad() {
        this.calls++;
        return this.message;
    }
}
