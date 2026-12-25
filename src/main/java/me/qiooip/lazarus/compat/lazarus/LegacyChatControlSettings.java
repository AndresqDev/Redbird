package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.chatcontrol.api.ChatControlSettings;

public final class LegacyChatControlSettings implements ChatControlSettings {

    @Override
    public int defaultDelay() {
        return Config.DEFAULT_CHAT_DELAY;
    }
}
