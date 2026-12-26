package me.qiooip.lazarus.modules.chat.support;

import me.qiooip.lazarus.modules.chat.api.ChatSettings;

public final class FakeChatSettings implements ChatSettings {

    public boolean chatFormatEnabled = true;
    public boolean usePlayerDisplayName;
    public String chatFormat = "\u00a76[\u00a7c*\u00a76] <displayName>\u00a77: ";
    public String chatFormatWithFaction = "\u00a76[<faction>\u00a76] <displayName>\u00a77: ";
    public int lffCommandCooldown = 300;

    @Override
    public boolean chatFormatEnabled() {
        return this.chatFormatEnabled;
    }

    @Override
    public boolean usePlayerDisplayName() {
        return this.usePlayerDisplayName;
    }

    @Override
    public String chatFormat() {
        return this.chatFormat;
    }

    @Override
    public String chatFormatWithFaction() {
        return this.chatFormatWithFaction;
    }

    @Override
    public int lffCommandCooldown() {
        return this.lffCommandCooldown;
    }
}
