package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Config;
import me.qiooip.lazarus.modules.chat.api.ChatSettings;

public final class LegacyChatSettings implements ChatSettings {

    @Override
    public boolean chatFormatEnabled() {
        return Config.CHAT_FORMAT_ENABLED;
    }

    @Override
    public boolean usePlayerDisplayName() {
        return Config.CHAT_FORMAT_USE_PLAYER_DISPLAY_NAME;
    }

    @Override
    public String chatFormat() {
        return Config.CHAT_FORMAT;
    }

    @Override
    public String chatFormatWithFaction() {
        return Config.CHAT_FORMAT_WITH_FACTION;
    }

    @Override
    public int lffCommandCooldown() {
        return Config.LFF_COMMAND_COOLDOWN;
    }
}
