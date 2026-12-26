package me.qiooip.lazarus.modules.factions.support;

import me.qiooip.lazarus.modules.factions.api.FactionsMessages;

public final class FakeFactionsMessages implements FactionsMessages {

    public String factionPrefix = "P";
    public String createCooldown = "create <time>";
    public String renameCooldown = "rename <time>";
    public String chatSpyEnabled = "spy-on";
    public String chatSpyDisabled = "spy-off";
    public String chatSpyFormat = "spy <format>";
    public String memberOnline = "online <player>";
    public String memberOffline = "offline <player>";

    @Override
    public String factionPrefix() {
        return this.factionPrefix;
    }

    @Override
    public String createCooldown() {
        return this.createCooldown;
    }

    @Override
    public String renameCooldown() {
        return this.renameCooldown;
    }

    @Override
    public String chatSpyEnabled() {
        return this.chatSpyEnabled;
    }

    @Override
    public String chatSpyDisabled() {
        return this.chatSpyDisabled;
    }

    @Override
    public String chatSpyFormat() {
        return this.chatSpyFormat;
    }

    @Override
    public String memberOnline() {
        return this.memberOnline;
    }

    @Override
    public String memberOffline() {
        return this.memberOffline;
    }
}
