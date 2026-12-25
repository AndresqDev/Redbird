package me.qiooip.lazarus.modules.chatcontrol.support;

import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlSettings;

public final class FakeChatControlSettings implements ChatControlSettings {

    public int defaultDelay;

    @Override
    public int defaultDelay() {
        return this.defaultDelay;
    }
}
