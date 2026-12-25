package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.staffchat.api.StaffChatMessages;

public final class LegacyStaffChatMessages implements StaffChatMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String commandsNoPermission() {
        return Language.COMMANDS_NO_PERMISSION;
    }

    @Override
    public String commandsForPlayersOnly() {
        return Language.COMMANDS_FOR_PLAYERS_ONLY;
    }

    @Override
    public String enabled() {
        return Language.STAFF_CHAT_ENABLED;
    }

    @Override
    public String disabled() {
        return Language.STAFF_CHAT_DISABLED;
    }

    @Override
    public String format() {
        return Language.STAFF_CHAT_FORMAT;
    }
}
