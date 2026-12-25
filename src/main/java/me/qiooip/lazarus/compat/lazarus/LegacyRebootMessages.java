package me.qiooip.lazarus.compat.lazarus;

import me.qiooip.lazarus.config.Language;
import me.qiooip.lazarus.modules.reboot.api.RebootMessage;
import me.qiooip.lazarus.modules.reboot.api.RebootMessages;

import java.util.List;

public final class LegacyRebootMessages implements RebootMessages {

    @Override
    public String prefix() {
        return Language.PREFIX;
    }

    @Override
    public String message(RebootMessage message) {
        switch(message) {
            case COMMANDS_NO_PERMISSION: return Language.COMMANDS_NO_PERMISSION;
            case COMMANDS_INVALID_DURATION: return Language.COMMANDS_INVALID_DURATION;
            case NOT_RUNNING: return Language.REBOOT_NOT_RUNNING;
            case ALREADY_RUNNING: return Language.REBOOT_ALREADY_RUNNING;
            default: throw new IllegalArgumentException("Unknown reboot message: " + message);
        }
    }

    @Override
    public List<String> usage() {
        return Language.REBOOT_USAGE;
    }

    @Override
    public List<String> broadcast() {
        return Language.REBOOT_BROADCAST;
    }

    @Override
    public List<String> canceled() {
        return Language.REBOOT_CANCELED;
    }

    @Override
    public String kickMessage() {
        return Language.REBOOT_PLAYER_KICK_MESSAGE;
    }
}
