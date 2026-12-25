package me.qiooip.lazarus.modules.staffchat.support;

import me.qiooip.lazarus.modules.staffchat.api.StaffChatMessages;

public final class FakeStaffChatMessages implements StaffChatMessages {

    public String prefix = "P";
    public String commandsNoPermission = "NO_PERMISSION";
    public String commandsForPlayersOnly = "PLAYERS_ONLY";
    public String enabled = "ENABLED";
    public String disabled = "DISABLED";
    public String format = "F <player> <message>";

    @Override
    public String prefix() {
        return this.prefix;
    }

    @Override
    public String commandsNoPermission() {
        return this.commandsNoPermission;
    }

    @Override
    public String commandsForPlayersOnly() {
        return this.commandsForPlayersOnly;
    }

    @Override
    public String enabled() {
        return this.enabled;
    }

    @Override
    public String disabled() {
        return this.disabled;
    }

    @Override
    public String format() {
        return this.format;
    }
}
